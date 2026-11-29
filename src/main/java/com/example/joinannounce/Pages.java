package com.example.joinannounce;

import java.io.File;
import java.util.*;
import java.util.regex.Pattern;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

/** 页面文件名就是子命令。一次加载整份快照，浏览页面不读取磁盘。 */
public final class Pages {
    private static final Pattern ID = Pattern.compile("[a-z0-9_-]{1,48}");
    private record Page(String title,String button,List<String> lines,int width,int buttonWidth) {}
    private volatile Map<String,Page> pages=Map.of();
    private final JoinAnnouncePlugin plugin;
    Pages(JoinAnnouncePlugin plugin){this.plugin=plugin;}
    void load(){
        File dir=new File(plugin.getDataFolder(),"pages");
        File[] files=dir.listFiles((d,n)->n.endsWith(".yml"));
        if(files==null) throw new IllegalArgumentException("无法读取公告页面目录");
        Map<String,Page> next=new TreeMap<>();
        for(File f:files){
            String id=f.getName().substring(0,f.getName().length()-4);
            try {
                if(!ID.matcher(id).matches() || Set.of("gg1","preview","reload").contains(id)) throw new IllegalArgumentException("页面名无效或已保留");
                var c=new YamlConfiguration();c.load(f);
                String title=c.getString("title","").trim();
                var lines=c.getStringList("lines");
                if(title.isBlank()||lines.isEmpty()) throw new IllegalArgumentException("缺少标题或正文");
                next.put(id,new Page(title,c.getString("button","知道了"),List.copyOf(lines),Math.clamp(c.getInt("width",300),60,600),Math.clamp(c.getInt("button-width",200),40,400)));
            }catch(Exception e){throw new IllegalArgumentException(f.getName()+"："+e.getMessage(),e);}
        }
        pages=Collections.unmodifiableMap(next);
    }
    public List<String> ids(){return List.copyOf(pages.keySet());}
    public boolean show(CommandSender sender,String id){
        Page p=pages.get(id.toLowerCase(Locale.ROOT)); if(p==null)return false;
        Player viewer=sender instanceof Player v?v:null;
        var a=plugin.announcements();var title=a.render(p.title(),viewer);
        var lines=p.lines().stream().map(s->a.render(s,viewer)).toList();
        if(viewer==null){sender.sendMessage(title);lines.forEach(sender::sendMessage);}
        else if ((id.equalsIgnoreCase("scjg") || id.equalsIgnoreCase("today")) && pages.containsKey("scjg") && pages.containsKey("today")) {
            var settings = new AnnouncementSettings.DialogSettings(p.title(),p.width(),p.button(),true,p.buttonWidth(),"",null,100);
            plugin.dialogs().showTabs(viewer,title,a.render(p.button(),viewer),lines,settings,id);
        } else plugin.dialogs().show(viewer,title,a.render(p.button(),viewer),null,lines,new AnnouncementSettings.DialogSettings(p.title(),p.width(),p.button(),true,p.buttonWidth(),"",null,100));
        return true;
    }
}
