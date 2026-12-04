package com.example.joinannounce;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.*;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.entity.Player;

/** 纯 Folia 26.2 路径：显示、倒计时、回调回写都使用官方实体调度器。 */
public final class AgreementService implements AutoCloseable {
    private final JoinAnnouncePlugin plugin;
    private final AgreementStore store;
    private final Map<UUID,Session> sessions=new ConcurrentHashMap<>();
    private volatile AgreementSettings settings;
    private volatile boolean closed;
    private static final class Session {
        final AgreementSettings settings;
        final boolean preview;
        final AtomicBoolean acted=new AtomicBoolean();
        long started;
        volatile ScheduledTask task;
        Session(AgreementSettings settings,boolean preview){this.settings=settings;this.preview=preview;}
        void cancel(){var t=task;if(t!=null)t.cancel();}
    }
    AgreementService(JoinAnnouncePlugin plugin) throws java.io.IOException {
        this.plugin=plugin;
        settings=AgreementSettings.load(new java.io.File(plugin.getDataFolder(),"agreement.yml"));
        store=new AgreementStore(plugin.getDataFolder().toPath().resolve("agreement-accepted"));
    }
    void reload(){settings=AgreementSettings.load(new java.io.File(plugin.getDataFolder(),"agreement.yml"));}
    public boolean pending(Player p){Session s=sessions.get(p.getUniqueId());return s!=null&&!s.preview;}
    /** join 事件已在所属线程；当场建门禁，延迟显示不会留下可操作间隙。 */
    boolean join(Player player){
        var c=settings;
        if(closed||!c.enabled()||(c.remember()&&store.contains(player.getUniqueId(),c.revision())))return false;
        open(player,c,false);
        return true;
    }
    public void preview(Player player){
        if(pending(player))return;
        open(player,settings,true);
    }
    private void open(Player p,AgreementSettings c,boolean preview){
        if(closed)return;
        UUID owner=p.getUniqueId();
        Session s=new Session(c,preview);
        Session old=sessions.put(p.getUniqueId(),s);
        if(old!=null)old.cancel();
        s.task=p.getScheduler().runDelayed(plugin,t->{
            if(!current(p,s))return;
            s.started=System.nanoTime();
            show(p,s);
            s.task=p.getScheduler().runAtFixedRate(plugin,timer->{
                if(!current(p,s)){timer.cancel();return;}
                if(System.nanoTime()-s.started>=Duration.ofSeconds(c.timeout()).toNanos()){
                    finish(p,s);
                    if(preview)p.closeDialog();else p.kick(text(c.kick(),p));
                }
            },()->retire(owner,s),20,20);
        },()->retire(owner,s),preview?1:c.delay());
        if(s.task==null)retire(p.getUniqueId(),s);
    }
    private boolean current(Player p,Session s){return !closed&&sessions.get(p.getUniqueId())==s&&p.isOnline();}
    private void show(Player p,Session s){
        var c=s.settings;
        UUID owner=p.getUniqueId();
        var options=ClickCallback.Options.builder().uses(1).lifetime(Duration.ofSeconds(c.timeout()+10)).build();
        var yes=ActionButton.builder(text(c.agree(),p)).width(c.buttonWidth())
            .action(DialogAction.customClick((view,audience)->{
                if(audience instanceof Player actor && actor.getUniqueId().equals(owner))
                    dispatch(actor,s,true);
            },options)).build();
        var no=ActionButton.builder(text(c.reject(),p)).width(c.buttonWidth())
            .action(DialogAction.customClick((view,audience)->{
                if(audience instanceof Player actor && actor.getUniqueId().equals(owner))
                    dispatch(actor,s,false);
            },options)).build();
        var body=c.content().stream().map(line->(DialogBody)DialogBody.plainMessage(text(line,p),c.width())).toList();
        p.showDialog(Dialog.create(b->b.empty().base(DialogBase.builder(text(c.title(),p))
            .body(body).canCloseWithEscape(false).pause(false).afterAction(DialogBase.DialogAfterAction.CLOSE).build())
            .type(DialogType.confirmation(yes,no))));
    }
    /** 仅恢复原窗口，不新建会话、不延长阅读期限。 */
    public void reopen(Player p){Session s=sessions.get(p.getUniqueId());if(s!=null&&!s.acted.get())show(p,s);}
    private void dispatch(Player p,Session s,boolean agree){
        if(closed)return;
        // 回调可能来自网络线程；只把动作投递到所有者线程，那里再核对会话和一次性状态。
        p.getScheduler().runDelayed(plugin,t->{
            if(!current(p,s)||!s.acted.compareAndSet(false,true))return;
            if(s.preview){finish(p,s);p.closeDialog();return;}
            if(!agree){finish(p,s);p.kick(text(s.settings.kick(),p));return;}
            if(!s.settings.remember()){admit(p,s);return;}
            UUID id=p.getUniqueId();
            store.save(id,s.settings.revision()).whenComplete((v,error)->{
                if(closed)return;
                p.getScheduler().runDelayed(plugin,task->{
                    if(!current(p,s))return;
                    if(error!=null){
                        plugin.getLogger().warning("入服同意记录保存失败："+id+"，"+error.getClass().getSimpleName());
                        finish(p,s);
                        p.kick(Component.text("入服确认暂时保存失败，请稍后重新连接；若一直失败，请联系管理员。"));
                    } else admit(p,s);
                },null,1);
            });
        },null,1);
    }
    private void admit(Player p,Session s){
        finish(p,s);
        p.closeDialog();
        plugin.announcements().announce(p,true);
    }
    private Component text(String raw,Player p){return plugin.announcements().render(raw,p);}
    private void finish(Player p,Session s){retire(p.getUniqueId(),s);}
    private void retire(UUID id,Session s){if(sessions.remove(id,s))s.cancel();}
    void quit(UUID id){Session s=sessions.remove(id);if(s!=null)s.cancel();}
    public void close(){closed=true;sessions.values().forEach(Session::cancel);sessions.clear();store.close();}
}
