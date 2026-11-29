package com.example.joinannounce;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.entity.Player;

/**
 * 26.2 的 dialog 弹窗（标题 + 多行正文 + 主按钮，可选第二个「外部链接」按钮）。
 *
 * <p>用运行时 {@link Dialog#create} 构造，不需要 bootstrapper / 数据包，也不需要把 dialog
 * 注册进注册表；{@link Player#showDialog} 只发给指定玩家。
 *
 * <p>只有一个按钮时用 notice 类型；配了更新日志链接时用 multiAction（2 列）并排显示，
 * 「开始冒险」按钮按 {@code button-width} 更宽，链接按钮按 {@code link-width} 更窄。
 *
 * 主按钮仅关闭客户端页面，不登记服务端回调。
 */
final class AnnouncementDialog {

    void show(final Player player, final Component title, final Component buttonLabel,
              final Component linkLabel, final List<Component> bodyLines,
              final AnnouncementSettings.DialogSettings settings) {
        final List<DialogBody> body = new ArrayList<>(bodyLines.size());
        for (final Component line : bodyLines) {
            body.add(DialogBody.plainMessage(line, settings.width()));
        }

        final ActionButton primary = primaryButton(buttonLabel, settings.buttonWidth());
        final ActionButton link = linkButton(linkLabel, settings);

        final Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title)
                        .externalTitle(title)
                        .canCloseWithEscape(settings.canCloseWithEscape())
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.CLOSE)
                        .body(body)
                        .build())
                .type(link == null
                        ? DialogType.notice(primary)
                        // confirmation 的两个按钮进固定页脚（multiAction 的按钮在可滚动正文里，会跟着内容滚走）。
                        // 顺序：链接按钮在前、主按钮在后——对话框关闭时会执行 no 按钮的动作，
                        // 把空回调的主按钮放 no，按 ESC 才不会触发打开浏览器。
                        : DialogType.confirmation(link, primary)));

        player.showDialog(dialog);
    }

    void showTabs(Player player, Component title, Component close, List<Component> lines,
                  AnnouncementSettings.DialogSettings settings, String current,List<Pages.Nav> entries,int columns) {
        var body = lines.stream().map(line -> (DialogBody) DialogBody.plainMessage(line,settings.width())).toList();
        var buttons = entries.stream().map(n->tab(n.label(),n.target(),current)).toList();
        player.showDialog(Dialog.create(b -> b.empty().base(DialogBase.builder(title).body(body)
            .canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.CLOSE).build())
            .type(DialogType.multiAction(buttons,primaryButton(close,settings.buttonWidth()),columns))));
    }
    private ActionButton tab(String text,String id,String current) {
        var color = current.equalsIgnoreCase(id) ? net.kyori.adventure.text.format.NamedTextColor.GOLD : net.kyori.adventure.text.format.NamedTextColor.WHITE;
        return ActionButton.builder(Component.text(text,color)).width(135)
            .action(DialogAction.staticAction(ClickEvent.runCommand("/jiujiudialog:jiujiudialog "+id))).build();
    }

    /** 主按钮：空回调，点击后界面由 afterAction(CLOSE) 关闭 */
    private ActionButton primaryButton(final Component label, final int width) {
        return ActionButton.builder(label).width(width).build();
    }

    /** 「查看完整更新日志」：静态点击事件，客户端直接在浏览器打开链接 */
    private ActionButton linkButton(
            final Component label, final AnnouncementSettings.DialogSettings settings) {
        if (settings.linkUrl() == null || label == null) {
            return null;
        }
        return ActionButton.builder(label)
                .width(settings.linkWidth())
                .tooltip(Component.text("在浏览器中打开更新日志"))
                .action(DialogAction.staticAction(ClickEvent.openUrl(settings.linkUrl().toString())))
                .build();
    }
}
