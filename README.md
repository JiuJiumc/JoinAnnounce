# JiuJiuDialog · 啾啾公告
版本 0.8.0，基于 SWUSTMC Club 的 JoinAnnounce f2d3d58（MIT）修改。此工程包含完整维护源码。
Java 25，Folia API 26.2.build.7-beta。Windows 执行 gradlew.bat clean build；成品 build/libs/JiuJiuDialog.jar。
可选主菜单接口依赖仅供编译，原作者随工程提供；不用安装主菜单即可查看公告。
玩家使用 /公告 或 /jiujiudialog，管理员使用 /公告 重载 或 /公告 预览。旧命令仍兼容。
默认不进服弹窗。方块或家具可绑定玩家命令 jiujiudialog，绑定由交互提供方负责。
配置在 plugins/JiuJiuDialog/config.yml。详见配置内中文注释。

/jjdialog gg1 使用原 config.yml；/jjdialog scjg 和 /jjdialog today 分别打开交易价格、今日更新，可用原生双按钮切换。复制页面文件并修改文件名和正文，执行 /jjdialog 重载 后即可按文件名打开。

页面导航由 buttons.yml 定义；各目标页共享同一组按钮，重载即可应用。

## 入服协议（26.2 Folia 维护线）

独立 `agreement.yml` 配置，内置默认关闭，不改变旧服行为；交付时提供的同名完整配置已开启。
用户上传的 DialogConfirm 格式已适配到本插件，不需要安装 DialogConfirm。
标题、完整正文、两个按钮、正文/按钮宽度、阅读超时和断开提示均可配置。
`timeout: 300` 是最长阅读时间5分钟，不是强制等待5分钟。
同意后异步原子写入 `agreement-accepted/<UUID>.txt`，成功后解除操作限制；保存失败不会当作已同意。
拒绝或超时断开连接；ESC不关闭协议。读协议期间不发原公告，确认后才发原配置中启用的公告。
同意记录按 UUID 和 `revision` 判断，重启后仍生效；修改条款后递增修订号可要求重新确认。
`remember-agreed-players: false` 时每次进服确认。
`/jjdialog agreement-preview` 需要原公告管理员权限，只展示预览，两按钮均只关闭、不保存、不踢人。
`/jjdialog 重载` 加载配置；正在阅读者沿用打开时的快照，新连接用新修订，不会突然替换正在阅读的条款。
未确认时禁止移动、聊天、命令、物品及方块交互，并免受伤害；其他插件覆盖窗口时，输入任意命令会恢复协议，原命令不执行，也不延长超时。
这是进服后的协议窗口，不是登录协议层；不为其他插件在进服事件内执行的发奖、传送或自动流程提供全局暂停保证。
本维护线面向 Folia（含本次核对的 Mizuki/Shiroha 26.2-f44c27e），直接使用官方实体调度API；不声明 Bukkit/Spigot兼容。
原生对话框沿用客户端字体，无新增CE字形、图集、贴图或着色器，也不要求重新发包。
