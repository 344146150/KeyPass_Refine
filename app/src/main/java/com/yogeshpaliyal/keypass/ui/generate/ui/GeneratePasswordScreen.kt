package com.yogeshpaliyal.keypass.ui.generate.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogeshpaliyal.keypass.R
import com.yogeshpaliyal.keypass.ui.generate.GeneratePasswordViewModel
import com.yogeshpaliyal.keypass.ui.generate.ui.utils.copyTextToClipboard
import com.yogeshpaliyal.keypass.ui.style.IcostColors
import com.yogeshpaliyal.keypass.ui.style.IcostTypography

@Composable
fun GeneratePasswordScreen(
    viewModel: GeneratePasswordViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.retrieveSavedPasswordConfig(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IcostColors.PageBackground)
    ) {
        Text(
            text = stringResource(id = R.string.generate_password),
            style = IcostTypography.PageTitle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            GeneratePasswordContent(
                viewState = viewState,
                onGeneratePasswordClick = viewModel::generatePassword,
                onCopyPasswordClick = { onCopyPasswordClick(context, viewState.password) },
                onPasswordLengthChange = viewModel::onPasswordLengthSliderChange,
                onUppercaseCheckedChange = viewModel::onUppercaseCheckedChange,
                onLowercaseCheckedChange = viewModel::onLowercaseCheckedChange,
                onNumbersCheckedChange = viewModel::onNumbersCheckedChange,
                onSymbolsCheckedChange = viewModel::onSymbolsCheckedChange,
                selectSymbolForPassword = viewModel::selectSymbolForPassword,
                onBlankSpacesCheckedChange = viewModel::onBlankSpacesCheckedChange
            )
        }
    }
}

private fun onCopyPasswordClick(context: Context, text: String) {
    copyTextToClipboard(context = context, text = text, label = "random_password")
    Toast
        .makeText(context, context.getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT)
        .show()
}
