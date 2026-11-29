package com.example.joinannounce.command;
import com.example.joinannounce.JoinAnnouncePlugin;
import org.bukkit.command.*;
import java.util.List;
public final class JoinAnnounceCommand implements TabExecutor {
    private final JoinAnnouncePlugin plugin;
    public JoinAnnounceCommand(JoinAnnouncePlugin plugin) { this.plugin=plugin; }
    private boolean admin(CommandSender s) { return s.hasPermission("jiujiudialog.admin") || s.hasPermission("joinannounce.admin"); }
    public boolean onCommand(CommandSender s, Command cmd,String label,String[] args) {
        if(args.length==0 || (args.length==1 && args[0].equals("查看"))) {
            if(s.hasPermission("jiujiudialog.view")) plugin.announcements().previewTo(s);
            else s.sendMessage("你没有查看公告的权限。");
        } else if (!admin(s)) s.sendMessage("你没有管理公告的权限。");
        else if(args.length==1 && (args[0].equals("重载") || args[0].equalsIgnoreCase("reload"))) {
            plugin.reloadSettings(); s.sendMessage(plugin.message("messages.reloaded","公告配置已重载。"));
        } else if(args.length==1 && (args[0].equals("预览") || args[0].equalsIgnoreCase("preview"))) plugin.announcements().previewTo(s);
        else s.sendMessage("用法：/公告 查看、/公告 预览、/公告 重载");
        return true;
    }
    public List<String> onTabComplete(CommandSender s, Command c,String l,String[] args) {
        return args.length==1 ? (admin(s)?List.of("查看","重载","预览"):List.of("查看")).stream().filter(v->v.startsWith(args[0])).toList():List.of();
    }
}
