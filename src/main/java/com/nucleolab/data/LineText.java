package com.nucleolab.data;

final class LineText {
    private LineText(){}
    static void add(ClinicText.Pair t){
        t.accept("block.nucleolab.lattice_pylon","Double-circuit lattice pylon","双回路钢桁架输电塔");
        t.accept("block.nucleolab.transmission_section","Substation assembly","输变电装配件");
        t.accept("block.nucleolab.step_up_station","Step-up substation","升压变电站");
        t.accept("block.nucleolab.step_down_station","Step-down substation","降压变电站");
        t.accept("block.nucleolab.salt_accumulator","Twin-tank molten salt store","双罐熔盐储热站");
        t.accept("item.nucleolab.conductor_spool","Stranded aluminium conductor reel","高压铝绞线卷轴");
        t.accept("hv.nucleolab.tip.pylon","Leave 17 blocks overhead. Face along the route. Space towers 32–48 blocks apart.","上方留 17 格，顺线路放置。相邻两塔水平间距 32–48 格。");
        t.accept("hv.nucleolab.tip.boost","Face away from the first tower. Run 1–7 straight Power Trunks from the turbine shaft end to the rear terminal. Sneak-use empty-handed for 400 V.","紧贴首塔向外放置。从大汽轮机机尾沿轴线直铺 1–7 格配电干线到后端子。潜行空手使用切换 400 V。");
        t.accept("hv.nucleolab.tip.drop","Face away from a remote tower. Connect a load or survey the rear terminal for district heat.","紧贴远端塔向外放置。后端接负载，可用调查仪连至供暖站。");
        t.accept("hv.nucleolab.tip.store","Run up to 7 straight bus bars sideways from a step-down terminal. Redstone holds the reserve.","从降压端子侧面直铺最多 7 格母线接入。红石可锁住储热。");
        t.accept("hv.nucleolab.tip.spool","Use on two towers. Sneak-use to cancel. One reel buys six conductors and one shield wire.","依次点两座塔，潜行使用取消。一卷架设两组三相导线及一根地线。");
        t.accept("hv.nucleolab.start","First tower at %1$s, %2$s, %3$s · select another","已选首塔 %1$s，%2$s，%3$s · 请点下一塔");
        t.accept("hv.nucleolab.cancel","Released the first tower","已取消选塔");
        t.accept("hv.nucleolab.pylon","Select a complete lattice pylon","请选结构完整的输电塔");
        t.accept("hv.nucleolab.space","Insufficient clearance or access at %1$s, %2$s, %3$s","空间或权限不足 · %1$s，%2$s，%3$s");
        t.accept("hv.nucleolab.denied","Check team access","检查团队权限");
        t.accept("hv.nucleolab.sleep","Waiting for chunks","区块休眠");
        t.accept("hv.nucleolab.dimension","Both towers must be in the same dimension","两塔需在同一维度");
        t.accept("hv.nucleolab.range","Keep 32–48 blocks horizontally and at most 12 vertically","水平间距 32–48 格，高差最多 12 格");
        t.accept("hv.nucleolab.alignment","Route along the mast axis. Use the other side for the next span.","沿塔的正反方向布线，从另一侧接续。");
        t.accept("hv.nucleolab.loop","This line already reaches that tower","两塔已连通，不能成环");
        t.accept("hv.nucleolab.full","Both tower connections are in use","两侧均已接线");
        t.accept("hv.nucleolab.limit","Limit of 16 towers on a feeder","一条线路最多 16 座塔");
        t.accept("hv.nucleolab.crossing","Obstruction in the wire path","导线受阻");
        t.accept("hv.nucleolab.ok","Span connected","架线完成");
        t.accept("hv.nucleolab.open","No circuit","线路未连通");
        t.accept("hv.nucleolab.duplicate","Keep one source per circuit","线路仅允许一座升压站");
        t.accept("hv.nucleolab.off","Redstone isolation","红石隔离");
        t.accept("hv.nucleolab.starved","No input","电源不足");
        t.accept("hv.nucleolab.fullLoad","No demand","负载已满");
        t.accept("hv.nucleolab.holding","Insulated","保温待机");
        t.accept("hv.nucleolab.peak","Peak discharge","放热调峰");
        t.accept("hv.nucleolab.active","Sending","输电中");
        t.accept("hv.nucleolab.charging","Storing heat","余电储热");
        t.accept("hv.nucleolab.low","Bypass · 400 V. Watch current and line losses.","旁路 400 V · 留意电流与损耗");
        t.accept("hv.nucleolab.high","Step-up restored · 10 kV","恢复升压 · 10 kV");
        t.accept("hv.nucleolab.warning","Live fittings · Electricity can arc through air. Keep clear and leave work to qualified crews.","瓷瓶带电 · 电弧可跨越空气。远离带电设备，检修交给专业人员。");
        t.accept("hv.nucleolab.heat","Mean %1$s °C · hot %2$s%%","均温 %1$s °C · 热盐 %2$s%%");
        t.accept("hv.nucleolab.meter","%1$s V · %2$s A · loss %3$s%%","%1$s V · %2$s A · 损耗 %3$s%%");
        t.accept("hv.nucleolab.flow","%1$s · %2$s m · %3$s FE/10t","%1$s · %2$s m · %3$s FE/10刻");
        t.accept("hv.nucleolab.reserve","%1$s · %2$s/%3$s MJ","%1$s · %2$s/%3$s MJ");
        t.accept("hv.nucleolab.ach.span","Across the valley","跨过山谷");
        t.accept("hv.nucleolab.goal.span","String a span between two steel towers.","用卷轴在两座桁架塔间完成一次架线。");
        t.accept("hv.nucleolab.ach.power","Ten thousand volts","万伏长途");
        t.accept("hv.nucleolab.goal.power","Inspect a working 10 kV feeder with an empty hand.","空手查看正在供电的 10 kV 线路。");
        t.accept("hv.nucleolab.ach.backup","Power after shutdown","停堆不停灯");
        t.accept("hv.nucleolab.goal.backup","Inspect the thermal store while it covers a shortfall.","空手查看正在放热补电的储热站。");
        t.accept("hv.nucleolab.demo","72 m corridor · amber steps up, blue steps down. Power the lever to test the salt reserve.","72 米走廊 · 橙升蓝降，打开拉杆测试熔盐供电。");
    }
}
