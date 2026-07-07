
const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
const weeks = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const days = Array.from({ length: 30 }, (_, i) => `${i + 1}日`)

function random(min: number, max: number) {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

export const dashboardLayouts: Record<string, any[]> = {
  sales_overview: [
    { type: 'metric', title: '销售总额', value: 12865400, unit: '元', label: '本月累计', color: '#0ea5e9', trend: 12.5, w: 3, h: 2 },
    { type: 'metric', title: '订单总数', value: 8642, label: '本月累计', color: '#10b981', trend: 8.3, w: 3, h: 2 },
    { type: 'metric', title: '客单价', value: 1489, unit: '元', label: '平均', color: '#f59e0b', trend: 3.8, w: 3, h: 2 },
    { type: 'metric', title: '退款金额', value: 286500, unit: '元', label: '本月累计', color: '#ef4444', trend: -5.2, w: 3, h: 2 },
    { type: 'bar', title: '月度销售趋势', w: 8, h: 3, xData: months, series: [
      { name: '销售额(万)', data: [820, 932, 901, 934, 1290, 1330, 1320, 1450, 1380, 1520, 1680, 1850] },
      { name: '订单数', data: [520, 612, 589, 623, 890, 910, 880, 980, 950, 1020, 1150, 1280] }
    ]},
    { type: 'pie', title: '销售渠道占比', w: 4, h: 3, data: [
      { name: '线上商城', value: 45 },
      { name: '线下门店', value: 28 },
      { name: '第三方平台', value: 18 },
      { name: '企业直供', value: 9 }
    ]},
    { type: 'bar', title: '各品类销售排行', w: 6, h: 3, xData: ['电子产品', '服装配饰', '食品饮料', '家居用品', '美妆个护', '母婴用品'], series: [
      { name: '销售额(万)', data: [3850, 2680, 1920, 1650, 1420, 980] }
    ]},
    { type: 'table', title: '热销商品TOP5', w: 6, h: 3, columns: [
      { prop: 'rank', label: '排名', width: 60 },
      { prop: 'name', label: '商品名称' },
      { prop: 'sales', label: '销量' },
      { prop: 'amount', label: '销售额' }
    ], data: [
      { rank: 1, name: '智能手机Pro Max', sales: '2,856件', amount: '285.6万' },
      { rank: 2, name: '无线蓝牙耳机', sales: '5,420件', amount: '162.6万' },
      { rank: 3, name: '智能手表S8', sales: '1,980件', amount: '158.4万' },
      { rank: 4, name: '平板电脑Air', sales: '1,250件', amount: '125.0万' },
      { rank: 5, name: '运动手环Pro', sales: '3,680件', amount: '92.0万' }
    ]}
  ],

  user_behavior: [
    { type: 'metric', title: '日活用户', value: 58620, label: '今日DAU', color: '#0ea5e9', trend: 6.8, w: 3, h: 2 },
    { type: 'metric', title: '新增用户', value: 3256, label: '今日新增', color: '#10b981', trend: 15.2, w: 3, h: 2 },
    { type: 'metric', title: '平均停留', value: '12分36秒', label: '人均时长', color: '#f59e0b', trend: 4.1, w: 3, h: 2 },
    { type: 'metric', title: '跳出率', value: '32.5%', label: '首页跳出', color: '#ef4444', trend: -2.8, w: 3, h: 2 },
    { type: 'area', title: '用户活跃趋势', w: 8, h: 3, xData: days, color: '#0ea5e9',
      data: Array.from({ length: 30 }, () => random(35000, 65000))
    },
    { type: 'pie', title: '用户终端分布', w: 4, h: 3, data: [
      { name: 'iOS', value: 42 },
      { name: 'Android', value: 48 },
      { name: 'Web', value: 8 },
      { name: '小程序', value: 2 }
    ]},
    { type: 'bar', title: '页面访问排行', w: 6, h: 3, xData: ['首页', '商品详情', '购物车', '订单页', '个人中心', '搜索页'], series: [
      { name: 'PV(万)', data: [28.5, 19.2, 12.8, 9.6, 8.4, 6.2] }
    ]},
    { type: 'progress', title: '用户留存率', w: 6, h: 3, items: [
      { label: '次日留存', value: 68, color: '#10b981' },
      { label: '7日留存', value: 42, color: '#0ea5e9' },
      { label: '30日留存', value: 28, color: '#f59e0b' },
      { label: '90日留存', value: 15, color: '#8b5cf6' }
    ]}
  ],

  quality_monitor: [
    { type: 'metric', title: '规则总数', value: 49, label: '质量规则', color: '#0ea5e9', w: 3, h: 2 },
    { type: 'metric', title: '执行次数', value: 1280, label: '本月累计', color: '#10b981', trend: 12, w: 3, h: 2 },
    { type: 'metric', title: '通过率', value: '94.2%', label: '整体', color: '#10b981', trend: 1.5, w: 3, h: 2 },
    { type: 'metric', title: '异常数', value: 74, label: '本月异常', color: '#ef4444', trend: -8.3, w: 3, h: 2 },
    { type: 'line', title: '质量趋势', w: 8, h: 3, xData: months, series: [
      { name: '通过率(%)', data: [88, 90, 89, 92, 91, 93, 92, 94, 93, 94, 95, 94.2] },
      { name: '异常数', data: [156, 142, 148, 112, 120, 95, 98, 78, 82, 72, 68, 74] }
    ]},
    { type: 'pie', title: '规则类型分布', w: 4, h: 3, data: [
      { name: '完整性', value: 35 },
      { name: '准确性', value: 28 },
      { name: '一致性', value: 20 },
      { name: '唯一性', value: 12 },
      { name: '及时性', value: 5 }
    ]},
    { type: 'bar', title: '各表质量评分', w: 7, h: 3, xData: ['用户表', '订单表', '商品表', '支付表', '物流表', '库存表', '会员表'], series: [
      { name: '评分', data: [96, 94, 92, 95, 89, 91, 93] }
    ]},
    { type: 'table', title: '最近异常记录', w: 5, h: 3, columns: [
      { prop: 'table', label: '表名' },
      { prop: 'rule', label: '规则' },
      { prop: 'level', label: '级别', width: 80, type: 'tag', tagMap: { '严重': 'danger', '警告': 'warning', '提示': 'info' } }
    ], data: [
      { table: 'order_info', rule: '金额非空校验', level: '严重' },
      { table: 'user_profile', rule: '手机号格式', level: '警告' },
      { table: 'product_sku', rule: '库存非负', level: '严重' },
      { table: 'payment_log', rule: '状态一致性', level: '警告' },
      { table: 'delivery', rule: '时间顺序', level: '提示' }
    ]}
  ],

  realtime_order: [
    { type: 'metric', title: '实时订单', value: 2856, label: '今日订单', color: '#ef4444', w: 4, h: 2 },
    { type: 'metric', title: '实时销售额', value: '42.8万', label: '今日GMV', color: '#10b981', w: 4, h: 2 },
    { type: 'metric', title: '在线支付', value: '86.5%', label: '支付占比', color: '#0ea5e9', w: 4, h: 2 },
    { type: 'area', title: '今日实时订单', w: 12, h: 3, xData: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00'], color: '#ef4444',
      data: [120, 80, 65, 95, 280, 420, 380, 450, 520, 680, 580, 320]
    },
    { type: 'pie', title: '订单状态分布', w: 5, h: 3, data: [
      { name: '待支付', value: 15 },
      { name: '已支付', value: 42 },
      { name: '已发货', value: 28 },
      { name: '已完成', value: 12 },
      { name: '已取消', value: 3 }
    ]},
    { type: 'bar', title: '各时段订单量', w: 7, h: 3, xData: ['0-4点', '4-8点', '8-12点', '12-16点', '16-20点', '20-24点'], series: [
      { name: '订单量', data: [280, 580, 1420, 1850, 2180, 1560] }
    ]}
  ],

  sales_dashboard: [
    { type: 'metric', title: '本月销售额', value: 8562000, unit: '元', label: '目标完成78%', color: '#0ea5e9', trend: 18.5, w: 3, h: 2 },
    { type: 'metric', title: '销售目标', value: 11000000, unit: '元', label: '月度目标', color: '#8b5cf6', w: 3, h: 2 },
    { type: 'metric', title: '完成率', value: '77.8%', label: '目标进度', color: '#10b981', w: 3, h: 2 },
    { type: 'metric', title: '同比增长', value: '+23.5%', label: '去年同期', color: '#f59e0b', w: 3, h: 2 },
    { type: 'line', title: '销售目标完成趋势', w: 8, h: 3, xData: months, series: [
      { name: '实际(万)', data: [620, 680, 750, 820, 900, 950, 980, 1020, 1050, 1100, 1150, 1200] },
      { name: '目标(万)', data: [700, 750, 800, 850, 900, 950, 1000, 1050, 1100, 1150, 1200, 1250] }
    ]},
    { type: 'pie', title: '区域销售占比', w: 4, h: 3, data: [
      { name: '华东', value: 32 },
      { name: '华南', value: 25 },
      { name: '华北', value: 20 },
      { name: '西南', value: 12 },
      { name: '其他', value: 11 }
    ]},
    { type: 'bar', title: '销售团队业绩排行', w: 12, h: 3, xData: ['一部', '二部', '三部', '四部', '五部', '六部', '七部'], series: [
      { name: '销售额(万)', data: [1850, 1620, 1480, 1320, 1180, 980, 820] }
    ]}
  ],

  user_operation_dashboard: [
    { type: 'metric', title: '总用户数', value: 586200, label: '累计注册', color: '#0ea5e9', trend: 5.2, w: 3, h: 2 },
    { type: 'metric', title: '活跃用户', value: 186500, label: '月活MAU', color: '#10b981', trend: 8.6, w: 3, h: 2 },
    { type: 'metric', title: '付费用户', value: 98500, label: '付费会员', color: '#f59e0b', trend: 12.3, w: 3, h: 2 },
    { type: 'metric', title: '付费率', value: '16.8%', label: '付费转化', color: '#8b5cf6', trend: 2.1, w: 3, h: 2 },
    { type: 'area', title: '用户增长趋势', w: 8, h: 3, xData: months, color: '#10b981',
      data: [280000, 320000, 360000, 395000, 430000, 468000, 495000, 520000, 545000, 560000, 575000, 586200]
    },
    { type: 'pie', title: '用户等级分布', w: 4, h: 3, data: [
      { name: '普通用户', value: 58 },
      { name: '银卡会员', value: 22 },
      { name: '金卡会员', value: 12 },
      { name: '钻石会员', value: 5 },
      { name: '黑卡会员', value: 3 }
    ]},
    { type: 'bar', title: '用户来源渠道', w: 6, h: 3, xData: ['自然注册', '应用商店', '渠道推广', '好友邀请', '活动引流', '其他'], series: [
      { name: '用户数(万)', data: [18.5, 15.2, 12.8, 8.6, 2.5, 1.8] }
    ]},
    { type: 'progress', title: '核心转化漏斗', w: 6, h: 3, items: [
      { label: '访问用户', value: 100, color: '#0ea5e9' },
      { label: '注册用户', value: 68, color: '#10b981' },
      { label: '活跃用户', value: 42, color: '#f59e0b' },
      { label: '付费用户', value: 17, color: '#8b5cf6' }
    ]}
  ],

  order_monitor_dashboard: [
    { type: 'metric', title: '今日订单', value: 5682, label: '订单总数', color: '#0ea5e9', trend: 10.2, w: 3, h: 2 },
    { type: 'metric', title: '待处理', value: 328, label: '待发货', color: '#f59e0b', w: 3, h: 2 },
    { type: 'metric', title: '已发货', value: 3856, label: '配送中', color: '#0ea5e9', w: 3, h: 2 },
    { type: 'metric', title: '异常订单', value: 15, label: '需处理', color: '#ef4444', trend: -5, w: 3, h: 2 },
    { type: 'line', title: '近30天订单趋势', w: 8, h: 3, xData: days, series: [
      { name: '订单量', data: Array.from({ length: 30 }, () => random(4000, 7000)) },
      { name: '发货量', data: Array.from({ length: 30 }, () => random(3500, 6500)) }
    ]},
    { type: 'pie', title: '订单类型', w: 4, h: 3, data: [
      { name: '普通订单', value: 65 },
      { name: '预售订单', value: 15 },
      { name: '拼团订单', value: 12 },
      { name: '秒杀订单', value: 8 }
    ]},
    { type: 'table', title: '最近订单', w: 12, h: 3, columns: [
      { prop: 'orderNo', label: '订单号', width: 150 },
      { prop: 'user', label: '用户' },
      { prop: 'amount', label: '金额', width: 100 },
      { prop: 'status', label: '状态', width: 100, type: 'tag', tagMap: { '待支付': 'warning', '已支付': 'primary', '已发货': 'info', '已完成': 'success' } },
      { prop: 'time', label: '时间', width: 150 }
    ], data: [
      { orderNo: 'ORD202607070001', user: '用户***123', amount: '¥599.00', status: '已支付', time: '2026-07-07 14:32:15' },
      { orderNo: 'ORD202607070002', user: '用户***456', amount: '¥1,299.00', status: '已发货', time: '2026-07-07 14:28:03' },
      { orderNo: 'ORD202607070003', user: '用户***789', amount: '¥89.50', status: '待支付', time: '2026-07-07 14:25:47' },
      { orderNo: 'ORD202607070004', user: '用户***012', amount: '¥2,580.00', status: '已完成', time: '2026-07-07 14:20:12' },
      { orderNo: 'ORD202607070005', user: '用户***345', amount: '¥356.80', status: '已支付', time: '2026-07-07 14:15:36' }
    ]}
  ],

  finance_analysis_dashboard: [
    { type: 'metric', title: '营收总额', value: 12856000, unit: '元', label: '本月营收', color: '#10b981', trend: 15.8, w: 3, h: 2 },
    { type: 'metric', title: '成本总额', value: 8562000, unit: '元', label: '本月成本', color: '#ef4444', trend: 8.2, w: 3, h: 2 },
    { type: 'metric', title: '毛利率', value: '33.4%', label: '综合毛利', color: '#f59e0b', trend: 3.5, w: 3, h: 2 },
    { type: 'metric', title: '净利润', value: 2856000, unit: '元', label: '本月净利', color: '#0ea5e9', trend: 22.6, w: 3, h: 2 },
    { type: 'bar', title: '月度营收成本对比', w: 8, h: 3, xData: months, series: [
      { name: '营收(万)', data: [820, 900, 950, 1020, 1100, 1180, 1200, 1250, 1300, 1350, 1400, 1480] },
      { name: '成本(万)', data: [620, 680, 720, 760, 800, 850, 860, 880, 900, 920, 940, 960] }
    ]},
    { type: 'pie', title: '成本构成', w: 4, h: 3, data: [
      { name: '商品成本', value: 55 },
      { name: '运营成本', value: 18 },
      { name: '人力成本', value: 15 },
      { name: '营销费用', value: 8 },
      { name: '其他', value: 4 }
    ]},
    { type: 'line', title: '利润率趋势', w: 6, h: 3, xData: months, series: [
      { name: '毛利率(%)', data: [24.4, 24.4, 24.2, 25.5, 27.3, 28.0, 28.3, 29.6, 30.8, 31.9, 32.9, 33.4] },
      { name: '净利率(%)', data: [12.2, 13.1, 13.8, 15.2, 16.8, 17.8, 18.5, 19.8, 20.5, 21.2, 22.0, 22.2] }
    ]},
    { type: 'bar', title: '各业务线营收', w: 6, h: 3, xData: ['零售业务', '批发业务', '企业服务', '增值服务', '其他'], series: [
      { name: '营收(万)', data: [5280, 3560, 2280, 1280, 456] }
    ]}
  ],

  product_operation_dashboard: [
    { type: 'metric', title: '在售商品', value: 2856, label: 'SKU总数', color: '#0ea5e9', w: 3, h: 2 },
    { type: 'metric', title: '新品上架', value: 128, label: '本月新增', color: '#10b981', trend: 15, w: 3, h: 2 },
    { type: 'metric', title: '库存预警', value: 42, label: '低库存', color: '#ef4444', w: 3, h: 2 },
    { type: 'metric', title: '动销率', value: '78.5%', label: '30天动销', color: '#f59e0b', trend: 2.8, w: 3, h: 2 },
    { type: 'bar', title: '品类商品分布', w: 8, h: 3, xData: ['电子产品', '服装', '食品', '家居', '美妆', '母婴', '图书', '运动'], series: [
      { name: 'SKU数', data: [580, 520, 420, 380, 320, 280, 210, 146] }
    ]},
    { type: 'pie', title: '商品状态', w: 4, h: 3, data: [
      { name: '在售', value: 72 },
      { name: '下架', value: 15 },
      { name: '售罄', value: 8 },
      { name: '预售', value: 5 }
    ]},
    { type: 'table', title: '低库存预警', w: 6, h: 3, columns: [
      { prop: 'name', label: '商品名称' },
      { prop: 'stock', label: '库存' },
      { prop: 'warn', label: '预警线', width: 80 }
    ], data: [
      { name: '智能手机Pro Max', stock: 58, warn: 100 },
      { name: '无线蓝牙耳机', stock: 32, warn: 200 },
      { name: '智能手表S8', stock: 25, warn: 80 },
      { name: '平板电脑Air', stock: 18, warn: 50 },
      { name: '运动手环Pro', stock: 65, warn: 300 }
    ]},
    { type: 'bar', title: '本月新品上架', w: 6, h: 3, xData: ['第1周', '第2周', '第3周', '第4周'], series: [
      { name: '新品数', data: [28, 35, 32, 33] }
    ]}
  ],

  quality_dashboard: [
    { type: 'metric', title: '数据质量分', value: 94.2, label: '综合评分', color: '#10b981', trend: 1.2, w: 3, h: 2 },
    { type: 'metric', title: '监控规则', value: 49, label: '规则总数', color: '#0ea5e9', w: 3, h: 2 },
    { type: 'metric', title: '异常项', value: 28, label: '待处理', color: '#ef4444', trend: -15, w: 3, h: 2 },
    { type: 'metric', title: '覆盖率', value: '85.6%', label: '表覆盖率', color: '#f59e0b', trend: 5.3, w: 3, h: 2 },
    { type: 'line', title: '质量评分趋势', w: 8, h: 3, xData: weeks, series: [
      { name: '完整性', data: [92, 93, 92, 94, 93, 95, 94] },
      { name: '准确性', data: [88, 89, 90, 91, 90, 92, 93] },
      { name: '一致性', data: [95, 94, 95, 96, 95, 96, 97] }
    ]},
    { type: 'pie', title: '问题分布', w: 4, h: 3, data: [
      { name: '空值', value: 35 },
      { name: '格式错误', value: 28 },
      { name: '重复数据', value: 18 },
      { name: '范围异常', value: 12 },
      { name: '关联不一致', value: 7 }
    ]},
    { type: 'progress', title: '各维度评分', w: 6, h: 3, items: [
      { label: '完整性', value: 94, color: '#10b981' },
      { label: '准确性', value: 92, color: '#0ea5e9' },
      { label: '一致性', value: 96, color: '#8b5cf6' },
      { label: '唯一性', value: 88, color: '#f59e0b' },
      { label: '及时性', value: 85, color: '#ef4444' }
    ]},
    { type: 'table', title: '质量报告', w: 6, h: 3, columns: [
      { prop: 'name', label: '报告名称' },
      { prop: 'score', label: '评分', width: 80 },
      { prop: 'date', label: '日期', width: 100 }
    ], data: [
      { name: '用户数据质量周报', score: '95.2', date: '07-07' },
      { name: '订单数据质量周报', score: '93.8', date: '07-07' },
      { name: '商品数据质量周报', score: '91.5', date: '07-07' },
      { name: '支付数据质量月报', score: '94.6', date: '06-30' },
      { name: '全量数据质量月报', score: '92.8', date: '06-30' }
    ]}
  ],

  operation_overview_dashboard: [
    { type: 'metric', title: 'GMV', value: 28560000, unit: '元', label: '本月总成交额', color: '#0ea5e9', trend: 18.5, w: 3, h: 2 },
    { type: 'metric', title: '订单量', value: 56820, label: '本月订单', color: '#10b981', trend: 12.3, w: 3, h: 2 },
    { type: 'metric', title: '用户数', value: 586200, label: '总用户', color: '#f59e0b', trend: 8.6, w: 3, h: 2 },
    { type: 'metric', title: '转化率', value: '5.8%', label: '访客转付费', color: '#8b5cf6', trend: 0.5, w: 3, h: 2 },
    { type: 'line', title: '核心指标趋势', w: 12, h: 3, xData: months, series: [
      { name: 'GMV(万)', data: [15200, 16800, 17500, 18200, 19500, 21000, 22500, 23800, 25200, 26500, 27500, 28560] },
      { name: '订单数(千)', data: [32, 35, 38, 40, 43, 46, 48, 50, 52, 54, 55, 57] }
    ]},
    { type: 'bar', title: '各业务线贡献', w: 6, h: 3, xData: ['电商', '本地生活', '企业服务', '广告', '增值服务'], series: [
      { name: '营收占比(%)', data: [58, 18, 12, 8, 4] }
    ]},
    { type: 'pie', title: '流量来源', w: 6, h: 3, data: [
      { name: '直接访问', value: 32 },
      { name: '搜索引擎', value: 25 },
      { name: '社交媒体', value: 20 },
      { name: '广告投放', value: 15 },
      { name: '其他', value: 8 }
    ]}
  ],

  customer_analysis_dashboard: [
    { type: 'metric', title: '客户总数', value: 586200, label: '累计客户', color: '#0ea5e9', trend: 6.8, w: 3, h: 2 },
    { type: 'metric', title: '新客户', value: 12850, label: '本月新增', color: '#10b981', trend: 15.2, w: 3, h: 2 },
    { type: 'metric', title: '客户价值', value: 486, unit: '元', label: 'ARPU值', color: '#f59e0b', trend: 8.5, w: 3, h: 2 },
    { type: 'metric', title: '复购率', value: '38.5%', label: '月度复购', color: '#8b5cf6', trend: 3.2, w: 3, h: 2 },
    { type: 'bar', title: '客户年龄分布', w: 7, h: 3, xData: ['18以下', '18-25', '26-35', '36-45', '46-55', '55以上'], series: [
      { name: '用户数(万)', data: [2.5, 18.6, 25.8, 12.5, 6.8, 2.4] }
    ]},
    { type: 'pie', title: '客户地域分布', w: 5, h: 3, data: [
      { name: '华东', value: 32 },
      { name: '华南', value: 25 },
      { name: '华北', value: 20 },
      { name: '华中', value: 12 },
      { name: '西南', value: 7 },
      { name: '其他', value: 4 }
    ]},
    { type: 'line', title: '客户增长趋势', w: 7, h: 3, xData: months, series: [
      { name: '新增客户', data: [8500, 9200, 10500, 11200, 12800, 13500, 14200, 13800, 14500, 15200, 13800, 12850] },
      { name: '流失客户', data: [2200, 2400, 2100, 2600, 2300, 2500, 2400, 2200, 2600, 2800, 2500, 2300] }
    ]},
    { type: 'progress', title: '客户分层', w: 5, h: 3, items: [
      { label: '高价值客户', value: 12, color: '#f59e0b' },
      { label: '重要发展客户', value: 20, color: '#0ea5e9' },
      { label: '重要保持客户', value: 28, color: '#10b981' },
      { label: '一般客户', value: 40, color: '#9ca3af' }
    ]}
  ],

  marketing_dashboard: [
    { type: 'metric', title: '活动总数', value: 28, label: '进行中12个', color: '#0ea5e9', w: 3, h: 2 },
    { type: 'metric', title: '活动曝光', value: 5860000, label: '累计曝光', color: '#f59e0b', trend: 25, w: 3, h: 2 },
    { type: 'metric', title: '点击率', value: '8.6%', label: '平均CTR', color: '#10b981', trend: 1.2, w: 3, h: 2 },
    { type: 'metric', title: 'ROI', value: '1:3.8', label: '投入产出比', color: '#8b5cf6', trend: 0.3, w: 3, h: 2 },
    { type: 'bar', title: '各活动效果对比', w: 8, h: 3, xData: ['618大促', '双11预售', '新人专享', '会员日', '品牌日', '秒杀'], series: [
      { name: 'GMV(万)', data: [580, 850, 320, 280, 420, 180] },
      { name: '新增用户', data: [2800, 3500, 5200, 1800, 2200, 1200] }
    ]},
    { type: 'pie', title: '渠道投放占比', w: 4, h: 3, data: [
      { name: '信息流', value: 35 },
      { name: '搜索广告', value: 28 },
      { name: '社交媒体', value: 20 },
      { name: '应用商店', value: 12 },
      { name: '其他', value: 5 }
    ]},
    { type: 'line', title: '活动转化漏斗', w: 6, h: 3, xData: ['曝光', '点击', '访问', '加购', '下单', '支付'], series: [
      { name: '人数', data: [5860000, 503960, 382600, 152800, 86500, 72800] }
    ]},
    { type: 'table', title: '正在进行的活动', w: 6, h: 3, columns: [
      { prop: 'name', label: '活动名称' },
      { prop: 'status', label: '状态', width: 80, type: 'tag', tagMap: { '进行中': 'success', '即将开始': 'warning', '已结束': 'info' } },
      { prop: 'roi', label: 'ROI', width: 80 }
    ], data: [
      { name: '7月会员专享日', status: '进行中', roi: '1:4.2' },
      { name: '暑期促销活动', status: '进行中', roi: '1:3.5' },
      { name: '新品首发预售', status: '进行中', roi: '1:3.8' },
      { name: '818大促预热', status: '即将开始', roi: '-' },
      { name: '品牌周年庆', status: '即将开始', roi: '-' }
    ]}
  ],

  ops_dashboard: [
    { type: 'metric', title: '系统可用率', value: '99.95%', label: '本月', color: '#10b981', w: 3, h: 2 },
    { type: 'metric', title: '服务响应', value: '128ms', label: '平均RT', color: '#0ea5e9', trend: -5, w: 3, h: 2 },
    { type: 'metric', title: '告警次数', value: 28, label: '本周告警', color: '#ef4444', trend: -15, w: 3, h: 2 },
    { type: 'metric', title: 'QPS', value: 3560, label: '峰值', color: '#f59e0b', w: 3, h: 2 },
    { type: 'line', title: '系统负载趋势', w: 8, h: 3, xData: days, series: [
      { name: 'CPU(%)', data: Array.from({ length: 30 }, () => random(30, 70)) },
      { name: '内存(%)', data: Array.from({ length: 30 }, () => random(40, 75)) }
    ]},
    { type: 'pie', title: '告警类型分布', w: 4, h: 3, data: [
      { name: '服务告警', value: 35 },
      { name: '数据库告警', value: 28 },
      { name: '网络告警', value: 18 },
      { name: '存储告警', value: 12 },
      { name: '其他', value: 7 }
    ]},
    { type: 'bar', title: '各服务响应时间', w: 6, h: 3, xData: ['用户服务', '订单服务', '商品服务', '支付服务', '搜索服务', '消息服务'], series: [
      { name: '平均RT(ms)', data: [45, 120, 68, 180, 95, 32] }
    ]},
    { type: 'table', title: '最近告警', w: 6, h: 3, columns: [
      { prop: 'time', label: '时间', width: 110 },
      { prop: 'service', label: '服务' },
      { prop: 'level', label: '级别', width: 70, type: 'tag', tagMap: { '严重': 'danger', '警告': 'warning', '提示': 'info' } }
    ], data: [
      { time: '14:32:15', service: 'order-service', level: '警告' },
      { time: '14:15:23', service: 'payment-service', level: '严重' },
      { time: '13:58:47', service: 'user-service', level: '提示' },
      { time: '13:42:10', service: 'db-postgres', level: '警告' },
      { time: '13:25:36', service: 'redis', level: '提示' }
    ]}
  ],

  supply_chain_dashboard: [
    { type: 'metric', title: '库存总值', value: 8560000, unit: '元', label: '当前库存', color: '#0ea5e9', trend: -2.5, w: 3, h: 2 },
    { type: 'metric', title: 'SKU数', value: 2856, label: '在库SKU', color: '#10b981', w: 3, h: 2 },
    { type: 'metric', title: '周转天数', value: 28, unit: '天', label: '平均周转', color: '#f59e0b', trend: -3, w: 3, h: 2 },
    { type: 'metric', title: '缺货率', value: '2.8%', label: '月度缺货', color: '#ef4444', trend: -0.5, w: 3, h: 2 },
    { type: 'bar', title: '各仓库库存分布', w: 8, h: 3, xData: ['华东仓', '华南仓', '华北仓', '西南仓', '华中仓', '东北仓'], series: [
      { name: '库存(万)', data: [285, 220, 180, 95, 102, 74] },
      { name: 'SKU数', data: [2580, 2200, 1980, 1200, 1350, 980] }
    ]},
    { type: 'pie', title: '供应商分布', w: 4, h: 3, data: [
      { name: '华东', value: 38 },
      { name: '华南', value: 25 },
      { name: '华北', value: 18 },
      { name: '进口', value: 12 },
      { name: '其他', value: 7 }
    ]},
    { type: 'line', title: '库存周转趋势', w: 6, h: 3, xData: months, series: [
      { name: '周转天数', data: [35, 34, 33, 32, 31, 30, 30, 29, 29, 28, 28, 28] }
    ]},
    { type: 'progress', title: '库存健康度', w: 6, h: 3, items: [
      { label: '健康库存', value: 65, color: '#10b981' },
      { label: '预警库存', value: 20, color: '#f59e0b' },
      { label: '滞销库存', value: 10, color: '#ef4444' },
      { label: '缺货', value: 5, color: '#6b7280' }
    ]}
  ],

  hr_analysis_dashboard: [
    { type: 'metric', title: '员工总数', value: 586, label: '在职员工', color: '#0ea5e9', trend: 2.8, w: 3, h: 2 },
    { type: 'metric', title: '本月入职', value: 18, label: '新员工', color: '#10b981', w: 3, h: 2 },
    { type: 'metric', title: '本月离职', value: 8, label: '离职率1.4%', color: '#ef4444', w: 3, h: 2 },
    { type: 'metric', title: '人均产出', value: 48560, unit: '元', label: '月人均营收', color: '#f59e0b', trend: 5.2, w: 3, h: 2 },
    { type: 'bar', title: '部门人员分布', w: 7, h: 3, xData: ['技术部', '产品部', '运营部', '市场部', '销售部', '人事部', '财务部'], series: [
      { name: '人数', data: [185, 68, 92, 58, 120, 28, 35] }
    ]},
    { type: 'pie', title: '职级分布', w: 5, h: 3, data: [
      { name: '实习生', value: 8 },
      { name: '初级', value: 32 },
      { name: '中级', value: 35 },
      { name: '高级', value: 18 },
      { name: '专家', value: 5 },
      { name: '管理', value: 2 }
    ]},
    { type: 'line', title: '人员变动趋势', w: 7, h: 3, xData: months, series: [
      { name: '入职', data: [22, 18, 25, 20, 15, 18, 22, 20, 18, 16, 15, 18] },
      { name: '离职', data: [8, 10, 6, 12, 8, 9, 7, 10, 8, 6, 9, 8] }
    ]},
    { type: 'progress', title: '人员结构', w: 5, h: 3, items: [
      { label: '技术岗', value: 45, color: '#0ea5e9' },
      { label: '产品运营', value: 25, color: '#10b981' },
      { label: '市场销售', value: 20, color: '#f59e0b' },
      { label: '职能支持', value: 10, color: '#8b5cf6' }
    ]}
  ]
}

export default dashboardLayouts
