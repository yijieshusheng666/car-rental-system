# 易租车 · 汽车租赁管理系统

易租车提供用户租车和商家运营两套界面。用户可以按租期和预算选车、查询门店、查看费用、预订、退订和评价。管理员可以办理取还车、维护车辆、管理评价、查看营收和导出 CSV。

![易租车首页](docs/screens/home.png)

## 本机运行

需要 JDK 17 或以上版本和 Maven 3.9。前端由 Spring Boot 提供，无需安装 Node.js。请先运行 `mvn -version`，确认 Maven 使用的 JDK。以下命令从仓库根目录开始执行，后续命令均在 `cardemo` 目录下运行。

```powershell
Set-Location cardemo
mvn clean verify
& "$env:JAVA_HOME/bin/java.exe" -jar target/cardemo-1.0.0.jar --spring.profiles.active=demo
```

macOS 或 Linux 可在 `cardemo` 目录执行 `java -jar target/cardemo-1.0.0.jar --spring.profiles.active=demo`。打开 [首页](http://127.0.0.1:8080/) 或 [商家后台](http://127.0.0.1:8080/admin.html)。端口占用时可在启动参数中添加 `--server.port=8090`。

### 答辩演示

演示模式只监听本机回环地址，使用临时 H2 内存库。重启后恢复 27 辆车、9 个城市的 12 家门店及示例订单。以下账号只在 `demo` 模式创建。

| 角色 | 账号 | 演示密码 |
| --- | --- | --- |
| 租客 | `13800000000` | `RentalDemo2026!` |
| 管理员 | `admin` | `AdminDemo2026!` |

1. 游客从首页选择上海和取车网点，保留默认两天租期，搜索丰田卡罗拉。在详情页选择全面保障，核对总额 336 元。
2. 进入预订页后用演示租客登录。点击“获取验证码”即可看到本地演示码。填写虚构的联系人信息，确认模拟支付。
3. 在“我的订单”查看新订单并退订。选择已有的已完成订单提交评价，再到对应车型详情查看评价。
4. 在独立隐私窗口用管理员账号登录。搜索 `ORD-12`，这笔示例订单已进入取车时段。依次确认取车、还车，观察工作台的订单状态、车辆数量与营收变化。
5. 在车辆管理中新增一辆测试车，再检查前台车型列表。通过工作台导出订单 CSV。

![商家工作台](docs/screens/admin.png)

## 保存业务数据

| 启动配置 | 数据位置 | 用户初始化 |
| --- | --- | --- |
| 默认，不指定 profile | 当前工作目录的 `data/rental.mv.db` | 自行注册 |
| `demo` | 本机内存，随进程清空 | 预置演示账号 |
| `mysql` | 独立的 MySQL 8 数据库 | 自行注册 |

在持久化模式下，可在首次启动前设置环境变量 `RENTAL_ADMIN_PASSWORD` 创建管理员 `admin`。初始密码需 12–64 个字符且不超过 72 字节。创建后应移除环境变量，后续改密通过个人中心完成。已有账号不会被启动参数覆盖。常规模式仅提供密码登录。

使用 MySQL 时先创建空库 `car_rental`，字符集选择 `utf8mb4`。为项目账号授权在该库内建表和读写数据。以下命令适用于 PowerShell 7。

```powershell
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/car_rental?serverTimezone=Asia/Shanghai&characterEncoding=utf8'
$env:DB_USER = Read-Host 'MySQL 用户名'
$env:DB_PASSWORD = Read-Host 'MySQL 密码' -MaskInput
$env:RENTAL_ADMIN_PASSWORD = Read-Host '首次启动的管理员密码' -MaskInput
& "$env:JAVA_HOME/bin/java.exe" -jar target/cardemo-1.0.0.jar --spring.profiles.active=mysql
```

启动时按 [建表脚本](cardemo/src/main/resources/sql/init.sql) 创建缺失表，门店表为空时载入[基础数据](cardemo/src/main/resources/sql/catalog.sql)。旧版 `car`、`rental_order`、`user`、`review` 表保持原样。新版使用独立表，不自动迁移旧账号或订单。

## 关键规则

- 采用北京时间，单次最多 90 天。按每 24 小时向上取整，租满 7 天时车辆租金减免 10%，优惠精确到分。三档保险分别为每天 0、30、50 元，每单另收 20 元服务费。
- 一条车辆记录代表一辆车。门店共用车队，取还车须在所选门店营业时间内完成。租期首尾衔接允许预订，时间重叠的待取车或已取车订单占用对应车辆。
- 订单可从待取车转为已取消，或由管理员在租期内办理取车，随后办理还车。取消保留历史记录。营收仅累计已完成订单。每笔已完成订单允许本人提交一条评价。
- 门店为示例网点，地图为示意图，查询路线会跳转到高德地图。车辆图片为生成的展示素材。验证码、保险、支付和退款均为教学模拟，请使用虚构信息。
- 助手默认按本地规则和数据库车型回答。设置 `GLM_API_KEY` 后，未在本地匹配的问题可转发给 GLM，模型名可用 `GLM_MODEL` 配置。请勿在对话中输入个人信息。

## 回归验证

`mvn clean verify` 会在独立 H2 测试库执行集成测试并打包。可选的浏览器测试需要 Python、Playwright 和一个刚启动的 `demo` 实例。测试会改变演示数据，重复运行前请重启演示实例。

```powershell
python -m pip install playwright
python -m playwright install chromium
python tests/demo_smoke.py
```

使用已安装的 Chrome 时可设置 `$env:BROWSER_CHANNEL='chrome'`。若应用端口已变更，设置同值的 `PORT` 环境变量。更多实现细节见[项目审查和验证记录](docs/review.md)。
