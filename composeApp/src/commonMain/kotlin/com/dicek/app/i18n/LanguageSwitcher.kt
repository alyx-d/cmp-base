package com.dicek.app.i18n

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp

@Composable
fun LanguageSwitcher(modifier: Modifier = Modifier) {
    val controller = LocalLanguageController.current
    val strings = appStrings()
    val languages = AppLanguage.entries

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = strings.languageLabel,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            languages.forEachIndexed { index, lang ->
                val label = when (lang) {
                    AppLanguage.System -> strings.languageSystem
                    AppLanguage.Zh -> strings.languageZh
                    AppLanguage.En -> strings.languageEn
                }
                SegmentedButton(
                    selected = controller.language == lang,
                    onClick = { controller.select(lang) },
                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = languages.size),
                    icon = {},
                    label = { Text(label) },
                )
            }
        }
    }
}
