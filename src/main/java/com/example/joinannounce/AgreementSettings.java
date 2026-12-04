package com.example.joinannounce;

import java.io.File;
import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;

/** 重载时构建快照；已打开的会话沿用原快照，下一次进服应用新修订。 */
record AgreementSettings(boolean enabled, String revision, boolean remember, int delay,
                         int timeout, int width, int buttonWidth, String title,
                         List<String> content, String agree, String reject, String kick) {
    static AgreementSettings load(File file) {
        try {
            var c = new YamlConfiguration();
            c.load(file);
            String revision = c.getString("revision", "1");
            if (!revision.matches("[A-Za-z0-9_.-]{1,64}")) throw new IllegalArgumentException("revision 仅限 1～64 位字母、数字、点、横线或下划线");
            var lines = List.copyOf(c.getStringList("dialog.content"));
            if (lines.isEmpty() || lines.size() > 256 || lines.stream().anyMatch(s -> s.length() > 4096))
                throw new IllegalArgumentException("正文必须为 1～256 行，每行不超过 4096 字符");
            return new AgreementSettings(bool(c,"enabled",false), revision,
                bool(c,"remember-agreed-players",true), number(c,"delay-ticks",60,1,1200),
                number(c,"dialog.timeout",300,10,3600), number(c,"dialog.width",380,120,600),
                number(c,"dialog.button-width",180,80,300), required(c,"dialog.title"), lines,
                required(c,"dialog.buttons.agree.text"), required(c,"dialog.buttons.reject.text"),
                required(c,"kick-messages"));
        } catch (Exception e) { throw new IllegalArgumentException("agreement.yml：" + e.getMessage(), e); }
    }
    private static String required(YamlConfiguration c,String path) {
        String value=c.getString(path, "");
        if(value.isBlank() || value.length()>4096) throw new IllegalArgumentException(path+" 不能为空或超过4096字符");
        return value;
    }
    private static int number(YamlConfiguration c,String path,int fallback,int min,int max) {
        int n=c.getInt(path,fallback);
        if(c.contains(path) && !c.isInt(path) || n<min || n>max) throw new IllegalArgumentException(path+" 范围 "+min+"～"+max);
        return n;
    }
    private static boolean bool(YamlConfiguration c,String path,boolean fallback){
        if(c.contains(path)&&!c.isBoolean(path))throw new IllegalArgumentException(path+" 必须是 true 或 false");
        return c.getBoolean(path,fallback);
    }
}
