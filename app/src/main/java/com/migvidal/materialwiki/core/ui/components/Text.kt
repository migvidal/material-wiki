package com.migvidal.materialwiki.core.ui.components

import android.graphics.Typeface
import android.text.Html
import android.text.Spannable
import android.text.TextPaint
import android.text.style.StyleSpan
import android.text.style.URLSpan
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
private fun Modifier.loading() = this
    .fillMaxWidth()
    .padding(vertical = 8.dp)
    .shimmer()

@Composable
fun CustomText(
    textOrNull: String?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    style: TextStyle = TextStyle.Default,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
) {
    Text(
        modifier = modifier.then(
            if (isLoading) Modifier.loading() else Modifier
        ),
        text = if (isLoading) "" else textOrNull ?: "",
        style = style,
        color = color,
        fontWeight = fontWeight,
    )
}

@Composable
fun CustomText(
    annotatedStringOrNull: AnnotatedString?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    style: TextStyle = TextStyle.Default,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
) {
    val placeholder = buildAnnotatedString {}
    Text(
        modifier = modifier.then(
            if (isLoading) Modifier.loading() else Modifier
        ),
        text = if (isLoading) placeholder else annotatedStringOrNull ?: placeholder,
        style = style,
        color = color,
        fontWeight = fontWeight,
    )
}

@Composable
fun CustomPreHeading(
    textOrNull: String?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    CustomText(
        textOrNull = textOrNull?.uppercase(),
        isLoading = isLoading,
        modifier = modifier
            .padding(top = 8.dp, bottom = 4.dp)
            .alpha(.6f),
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
fun HtmlView(htmlOrNull:String?, isLoading: Boolean, modifier: Modifier = Modifier, selectable: Boolean = false) {
    val textColor = MaterialTheme.colorScheme.onBackground.toArgb()
    val shimmer = if (isLoading) Modifier.shimmer() else Modifier
    AndroidView(
        modifier = modifier.then(shimmer),
        factory = { context ->
            TextView(context).also {
                it.setTextColor(textColor)
                it.setTextIsSelectable(selectable)
            }
        },
        update = { textView ->
            val html = htmlOrNull ?: ""
            val spannable = Html.fromHtml(
                html,
                Html.FROM_HTML_OPTION_USE_CSS_COLORS,
            ) as Spannable
            textView.text = spannable
        },
    )
}