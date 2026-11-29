# JiuJiuDialog · 啾啾公告
版本 0.7.0，基于 SWUSTMC Club 的 JoinAnnounce f2d3d58（MIT）修改。此工程包含完整维护源码。
Java 25，Folia API 26.2.build.7-beta。Windows 执行 gradlew.bat clean build；成品 build/libs/JiuJiuDialog.jar。
可选主菜单接口依赖仅供编译，原作者随工程提供；不用安装主菜单即可查看公告。
玩家使用 /公告 或 /jiujiudialog，管理员使用 /公告 重载 或 /公告 预览。旧命令仍兼容。
默认不进服弹窗。方块或家具可绑定玩家命令 jiujiudialog，绑定由交互提供方负责。
配置在 plugins/JiuJiuDialog/config.yml。详见配置内中文注释。

/jjdialog gg1 使用原 config.yml；/jjdialog scjg 和 /jjdialog today 分别打开交易价格、今日更新，可用原生双按钮切换。复制页面文件并修改文件名和正文，执行 /jjdialog 重载 后即可按文件名打开。

页面导航由 buttons.yml 定义；各目标页共享同一组按钮，重载即可应用。
