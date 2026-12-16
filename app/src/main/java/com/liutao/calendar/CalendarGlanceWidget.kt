package com.liutao.calendar

import android.annotation.SuppressLint
import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.nlf.calendar.Solar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId.systemDefault
import java.util.Date
import kotlin.math.ceil

class CalendarGlanceWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val refreshTick by refreshTrigger.collectAsState()
            val today = remember(refreshTick) { LocalDate.now() }
            CalendarWidgetContent(today = today)
        }
    }

    companion object {
        private val refreshTrigger = MutableStateFlow(0L)

        fun notifyDateCheck() {
            refreshTrigger.update { it + 1L }
        }

        suspend fun refreshAll(context: Context) {
            notifyDateCheck()
            CalendarGlanceWidget().updateAll(context)
        }
    }
}

@SuppressLint("ResourceType")
@Preview
@Composable
fun CalendarWidgetContent(today: LocalDate = LocalDate.now()) {
    val primaryColor = Color(235, 55, 21)
    val viewSize = LocalSize.current
    val viewWidth = viewSize.width.value.takeIf { it > 0f } ?: 320f
    val viewHeight = viewSize.height.value.takeIf { it > 0f } ?: 160f

    val leftWidthDp = ((viewWidth * 0.4f) - 4f).coerceAtLeast(100f)
    val rightWidthDp = (viewWidth - leftWidthDp).coerceAtLeast(140f)
    val verticalPadding = if (viewHeight < 160f) 6.dp else 10.dp

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(22.dp)
            .background(
                colorProvider = ColorProvider(Color(28, 28, 28)),
            )
    ) {
        LeftBox(
            today = today,
            primaryColor = primaryColor,
            width = leftWidthDp.dp,
            viewHeight = viewHeight,
            verticalPadding = verticalPadding
        )
        RightBox(
            today = today,
            primaryColor = primaryColor,
            rightWidthDp = rightWidthDp,
            viewHeight = viewHeight,
            verticalPadding = verticalPadding,
            modifier = GlanceModifier.defaultWeight()
        )
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun LeftBox(
    today: LocalDate,
    primaryColor: Color,
    width: Dp,
    viewHeight: Float,
    verticalPadding: Dp,
) {
    val cardHeight = (viewHeight - verticalPadding.value * 2f).coerceAtLeast(100f)
    val cardWidth = (width.value - 10f).coerceAtLeast(80f)

    val barFontSize = minOf(cardHeight * 0.112f, cardWidth * 0.155f).coerceIn(12f, 18f)
    val barVerticalPadding = (cardHeight * 0.036f).coerceIn(3f, 6f).dp
    val estimatedBarHeight = barFontSize * 1.38f + barVerticalPadding.value * 2f
    val middleHeight = (cardHeight - estimatedBarHeight * 2f).coerceAtLeast(44f)
    val dayFontSize = minOf(middleHeight * 0.69f, cardWidth * 0.54f).coerceIn(28f, 64f)

    val curDate = Date.from(today.atStartOfDay(systemDefault()).toInstant())
    val solar = Solar.fromDate(curDate)
    val lunar = solar.lunar

    Column(
        modifier = GlanceModifier
            .fillMaxHeight()
            .width(width)
            .padding(start = 10.dp, top = verticalPadding, bottom = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .cornerRadius(15.dp)
                .background(Color(255, 250, 250))
        ) {
            // 年月标题
            Text(
                text = "${today.year}年${today.month.value}月",
                maxLines = 1,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = barVerticalPadding)
                    .background(ColorProvider(primaryColor)),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = barFontSize.sp,
                    color = ColorProvider(Color.White),
                    textAlign = TextAlign.Center,
                )
            )
            // 当日日期
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = today.dayOfMonth.toString(),
                    maxLines = 1,
                    modifier = GlanceModifier.padding(top = (-dayFontSize * 0.12f).dp),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = dayFontSize.sp,
                        color = ColorProvider(Color.Black),
                    )
                )
            }
            // 农历日期
            Text(
                text = "${lunar.monthInChinese}月${lunar.dayInChinese}",
                maxLines = 1,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = barVerticalPadding)
                    .background(ColorProvider(primaryColor)),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = barFontSize.sp,
                    color = ColorProvider(Color.White),
                    textAlign = TextAlign.Center,
                )
            )
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun RightBox(
    today: LocalDate,
    primaryColor: Color,
    rightWidthDp: Float,
    viewHeight: Float,
    verticalPadding: Dp,
    modifier: GlanceModifier = GlanceModifier,
) {
    val firstDay = today.withDayOfMonth(1)
    val daysInMonth = YearMonth.from(today).lengthOfMonth()
    val firstDayOfWeek = (firstDay.dayOfWeek.value % 7)
    val weeks = ceil((firstDayOfWeek + daysInMonth) / 7f).toInt()
    val totalGrid = weeks * 7

    val daysList = buildList(totalGrid) {
        repeat(firstDayOfWeek) { add("") }
        for (d in 1..daysInMonth) add(d.toString())
        while (size < totalGrid) add("")
    }

    val totalRows = 1 + weeks
    val availableHeight = (viewHeight - verticalPadding.value * 2f).coerceAtLeast(80f)
    val rowHeightDp = availableHeight / totalRows
    val cellWidthDp = ((rightWidthDp - 12f) / 7f).coerceAtLeast(16f)
    val cellFontSize = minOf(rowHeightDp * 0.56f, cellWidthDp * 0.54f).coerceIn(10f, 16f).sp

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 6.dp, vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 星期栏：与所有日期行通过 defaultWeight() 均分实际高度，杜绝底部裁切
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach { dayOfWeek ->
                Box(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayOfWeek,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontWeight = FontWeight.Bold,
                            fontSize = cellFontSize
                        )
                    )
                }
            }
        }

        // 日期区域：按本月实际周数（4/5/6 周）等权平分剩余高度
        for (week in 0 until weeks) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until 7) {
                    val day = daysList[week * 7 + col]
                    val isToday = day == today.dayOfMonth.toString()

                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxHeight()
                            .cornerRadius(6.dp)
                            .background(
                                ColorProvider(if (isToday) primaryColor else Color.Transparent)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.ifEmpty { " " },
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontWeight = FontWeight.Bold,
                                fontSize = cellFontSize
                            )
                        )
                    }
                }
            }
        }
    }
}

// Receiver 注册
class CalendarGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = CalendarGlanceWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        CalendarGlanceWidget.notifyDateCheck()
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }
}