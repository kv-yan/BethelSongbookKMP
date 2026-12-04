package am.bethel.application.list.presentation.components

import am.bethel.application.common.presentation.components.ui.FontBold
import am.bethel.application.settings.domain.model.AppTheme
import am.bethel.application.common.presentation.components.ui.Shape16
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bethelsongbookkmp.composeapp.generated.resources.Res
import bethelsongbookkmp.composeapp.generated.resources.tab_alphabetical
import bethelsongbookkmp.composeapp.generated.resources.tab_by_number
import org.jetbrains.compose.resources.stringResource

@Composable
fun ListTabSelector(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    appTheme: AppTheme,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(
        stringResource(Res.string.tab_alphabetical),
        stringResource(Res.string.tab_by_number),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, appTheme.unfocusedColor, Shape16)
            .clip(Shape16)
            .background(appTheme.backgroundColor),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = selectedTab == index
            val shape = when (index) {
                0 -> RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 0.dp, bottomEnd = 0.dp)
                else -> RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = 16.dp, bottomEnd = 16.dp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (selected) appTheme.primaryColor else Color.Transparent, shape)
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontBold(),
                        fontSize = 14.sp,
                        color = if (selected) Color.White else appTheme.primaryTextColor,
                    ),
                )
            }
        }
    }
}