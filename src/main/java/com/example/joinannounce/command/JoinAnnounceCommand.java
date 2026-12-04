package com.example.joinannounce.command;
import com.example.joinannounce.JoinAnnouncePlugin;
import org.bukkit.command.*;
import java.util.List;
public final class JoinAnnounceCommand implements TabExecutor {
    private final JoinAnnouncePlugin plugin;
    public JoinAnnounceCommand(JoinAnnouncePlugin plugin) { this.plugin=plugin; }
    private boolean admin(CommandSender s) { return s.hasPermission("jiujiudialog.admin") || s.hasPermission("joinannounce.admin"); }
    public boolean onCommand(CommandSender s, Command cmd,String label,String[] args) {
        if(args.length==1 && args[0].equalsIgnoreCase("agreement-preview")){
            if(!admin(s))s.sendMessage("你没有预览协议的权限。");
            else if(s instanceof org.bukkit.entity.Player p)plugin.agreements().preview(p);
            else s.sendMessage("请在游戏内输入 /jjdialog agreement-preview；预览不会踢人或记录同意。");
            return true;
        }
        if(args.length==0 || (args.length==1 && (args[0].equals("查看") || args[0].equalsIgnoreCase("gg1")))) {
            if(s.hasPermission("jiujiudialog.view")) plugin.announcements().previewTo(s);
            else s.sendMessage("你没有查看公告的权限。");
        } else if(args.length==1 && plugin.pages().ids().contains(args[0].toLowerCase(java.util.Locale.ROOT))) {
            if(s.hasPermission("jiujiudialog.view")) plugin.pages().show(s,args[0]); else s.sendMessage("你没有查看公告的权限。");
        } else if(args.length==1 && !java.util.Set.of("重载","预览","reload","preview").contains(args[0].toLowerCase(java.util.Locale.ROOT))) s.sendMessage("没有这个公告页面。可用：gg1 "+String.join(" ",plugin.pages().ids()));
        else if (!admin(s)) s.sendMessage("你没有管理公告的权限。");
        else if(args.length==1 && (args[0].equals("重载") || args[0].equalsIgnoreCase("reload"))) {
            try { plugin.reloadSettings(); } catch(IllegalArgumentException e){s.sendMessage("重载失败："+e.getMessage());return true;} s.sendMessage(plugin.message("messages.reloaded","公告配置已重载。"));
        } else if(args.length==1 && (args[0].equals("预览") || args[0].equalsIgnoreCase("preview"))) plugin.announcements().previewTo(s);
        else s.sendMessage("用法：/公告 查看、/公告 预览、/公告 重载、/jjdialog agreement-preview");
        return true;
    }
    public List<String> onTabComplete(CommandSender s, Command c,String l,String[] args) {
        var names=new java.util.ArrayList<String>(); if(s.hasPermission("jiujiudialog.view")){names.add("gg1");names.addAll(plugin.pages().ids());names.add("查看");} if(admin(s)) names.addAll(List.of("重载","预览"));
        if(admin(s))names.add("agreement-preview");
        return args.length==1 ? names.stream().filter(v->v.startsWith(args[0])).toList():List.of();
    }
}
