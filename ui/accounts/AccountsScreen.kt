// AccountsScreen — заглушка экрана «Счета» (CRUD + переводы на этапе 7).

package com.acetools.finance.ui.accounts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.acetools.finance.R

@Composable
fun AccountsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.screen_in_development),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}