# Calendar 日历小组件

一个使用 Jetpack Glance 编写的原生 Android 桌面日历小组件，默认采用 **4×2** 布局，左侧展示当日公历与农历日期，右侧展示当月完整日历，方便在类原生系统桌面上快速查看日期。

## 预览

<img src="https://cdn.jsdelivr.net/gh/abcd498936590/calendar@master/preview.jpg" width="320" alt="日历小组件预览" />

## 特点

- 基于 Jetpack Glance 原生实现，支持 Android 12（API 31）及以上系统
- 默认 **4×2** 栅格布局，支持横向拖拽调整宽度
- 自适应不同屏幕分辨率与不同月份周数（4～6 周），避免底部行裁切
- 通过 `AlarmManager` 实现每日零点自动刷新

## 使用说明

- **电池省电策略**：请在系统应用设置中将本应用的省电策略设为 **无限制**，以免系统后台限制导致零点日期刷新不及时。
