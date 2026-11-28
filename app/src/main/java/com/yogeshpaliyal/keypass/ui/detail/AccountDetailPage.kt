package com.yogeshpaliyal.keypass.ui.detail

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.yogeshpaliyal.common.constants.ScannerType
import com.yogeshpaliyal.common.data.AccountModel
import com.yogeshpaliyal.common.utils.PasswordGenerator
import com.yogeshpaliyal.common.utils.TOTPHelper
import com.yogeshpaliyal.keypass.R
import com.yogeshpaliyal.keypass.ui.detail.components.DeleteConfirmation
import com.yogeshpaliyal.keypass.ui.nav.LocalUserSettings
import com.yogeshpaliyal.keypass.ui.redux.actions.CopyToClipboard
import com.yogeshpaliyal.keypass.ui.redux.actions.GoBackAction
import com.yogeshpaliyal.keypass.ui.redux.actions.NavigationAction
import com.yogeshpaliyal.keypass.ui.redux.actions.ToastAction
import com.yogeshpaliyal.keypass.ui.redux.states.AccountDetailState
import com.yogeshpaliyal.keypass.ui.style.GlassBackdrop
import com.yogeshpaliyal.keypass.ui.style.GlassChip
import com.yogeshpaliyal.keypass.ui.style.GlassColors
import com.yogeshpaliyal.keypass.ui.style.GlassDisclosureChip
import com.yogeshpaliyal.keypass.ui.style.GlassIconButton
import com.yogeshpaliyal.keypass.ui.style.GlassPanel
import com.yogeshpaliyal.keypass.ui.style.GlassPrimaryButton
import com.yogeshpaliyal.keypass.ui.style.GlassSection
import com.yogeshpaliyal.keypass.ui.style.GlassShapes
import com.yogeshpaliyal.keypass.ui.style.GlassTextField
import com.yogeshpaliyal.keypass.ui.style.GlassType
import com.yogeshpaliyal.keypass.ui.style.providerLabel
import org.reduxkotlin.compose.rememberDispatcher
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.MalformedURLException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
* @author Yogesh Paliyal
* yogeshpaliyal.foss@gmail.com
* https://techpaliyal.com
* created on 31-01-2021 10:38
*/

/**
 * 账户新建 / 编辑页。
 *
 * 两种形态：
 * - 完整形态（provider 为 null）：账户 / 密码与密钥 / 链接 / 更多
 * - compact 形态（provider 非空，从「互联」进入）：只有账号与密码
 */
@Composable
fun AccountDetailPage(
    id: Long?,
    provider: String? = null,
    onDismiss: (() -> Unit)? = null,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val dispatchAction = rememberDispatcher()
    val generatedQrCodeBitmap = remember { mutableStateOf<Bitmap?>(null) }
    val showDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }

    val accountModel = viewModel.accountModel.collectAsState().value
    val linkedAccounts = viewModel.linkedAccounts.collectAsState().value

    LaunchedEffect(key1 = id, key2 = provider) {
        viewModel.loadAccount(id, provider)
    }

    // compact 只用于「互联」里新建账户：新建 + 指定了平台。
    // 已经存在的账户（id 非空）始终走完整编辑页，否则标签、备注等信息没法维护。
    val compact = provider != null && id == null

    LaunchedEffect(accountModel.provider, accountModel.id) {
        viewModel.loadLinkedAccounts(accountModel.provider, accountModel.id)
    }

    val goBack: () -> Unit = {
        if (onDismiss != null) {
            onDismiss()
        } else {
            dispatchAction(GoBackAction)
        }
    }

    val launcher = rememberLauncherForActivityResult(QRScanner()) {
        when (it.type) {
            ScannerType.Password -> {
                viewModel.setAccountModel(accountModel.copy(password = it.scannedText))
            }
            ScannerType.Secret -> {
                it.scannedText ?: return@rememberLauncherForActivityResult
                var totp: TOTPHelper? = null
                try {
                    totp = TOTPHelper(it.scannedText)
                } catch (e: MalformedURLException) {
                    dispatchAction(ToastAction(R.string.invalid_secret_key))
                    return@rememberLauncherForActivityResult
                }
                var newAccountModel = accountModel.copy(secret = totp.secret)

                if (newAccountModel.title.isNullOrEmpty()) {
                    newAccountModel = newAccountModel.copy(title = totp.label)
                }

                if (newAccountModel.username.isNullOrEmpty()) {
                    newAccountModel = newAccountModel.copy(username = totp.issuer)
                }
                viewModel.setAccountModel(newAccountModel)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
        ) {
            AccountDetailTopBar(
                isEditing = accountModel.id != null,
                compact = compact,
                backPressed = goBack,
                onDeleteAccount = { showDeleteDialog.value = true },
                generateQrCodeClicked = {
                    showDialog.value = true
                    generatedQrCodeBitmap.value = viewModel.generateQrCode(accountModel)
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .imePadding(),
                contentAlignment = Alignment.Center
            ) {
                GlassPanel(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp, bottom = 16.dp)
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                ) {
                    AccountDetailGlassContent(
                        accountModel = accountModel,
                        linkedAccounts = linkedAccounts,
                        compact = compact,
                        updateAccountModel = { newAccountModel ->
                            viewModel.setAccountModel(newAccountModel)
                        },
                        copyToClipboardClicked = { value ->
                            dispatchAction(CopyToClipboard(value))
                        },
                        scanClicked = { launcher.launch(it) },
                        openLinkedAccount = { linked ->
                            dispatchAction(
                                NavigationAction(
                                    AccountDetailState(
                                        accountId = linked.id,
                                        provider = linked.provider
                                    )
                                )
                            )
                        },
                        onSaveClicked = {
                            // compact 模式不填名称时用账号兜底，保证互联页卡片有标题可显示
                            val model = if (compact && accountModel.title.isNullOrBlank()) {
                                accountModel.copy(title = accountModel.username)
                            } else {
                                accountModel
                            }
                            viewModel.insertOrUpdate(model, goBack)
                        }
                    )
                }
            }
        }

        if (showDialog.value) {
            QrCodeDialog(
                imageBitmap = generatedQrCodeBitmap.value?.asImageBitmap(),
                onDismiss = { showDialog.value = false }
            )
        }
    }

    DeleteConfirmation(
        showDeleteDialog.value,
        updateDialogVisibility = {
            showDeleteDialog.value = it
        },
        onDelete = {
            viewModel.deleteAccount(accountModel, goBack)
        }
    )
}

@Composable
private fun AccountDetailTopBar(
    isEditing: Boolean,
    compact: Boolean,
    backPressed: () -> Unit,
    onDeleteAccount: () -> Unit,
    generateQrCodeClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIconButton(
            icon = Icons.Rounded.ArrowBackIosNew,
            contentDescription = "返回",
            onClick = backPressed
        )

        Spacer(modifier = Modifier.weight(1f))

        if (isEditing) {
            GlassIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = "删除",
                modifier = Modifier.testTag("action_delete"),
                onClick = onDeleteAccount
            )
            if (!compact) {
                Spacer(modifier = Modifier.width(10.dp))
                GlassIconButton(
                    icon = Icons.Rounded.QrCode2,
                    contentDescription = "导出为二维码",
                    modifier = Modifier.testTag("action_export_qr"),
                    onClick = generateQrCodeClicked
                )
            }
        }

        // 「生成密码」Tab 已下线，密码配置入口一并停用（页面代码仍保留）
        // Spacer(modifier = Modifier.width(10.dp))
        // GlassIconButton(
        //     icon = Icons.Rounded.Password,
        //     contentDescription = "打开密码配置",
        //     modifier = Modifier.testTag("action_configure_password"),
        //     onClick = { dispatchAction(NavigationAction(PasswordGeneratorState(showDock = false))) }
        // )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountDetailGlassContent(
    accountModel: AccountModel,
    linkedAccounts: List<AccountModel>,
    compact: Boolean,
    updateAccountModel: (AccountModel) -> Unit,
    copyToClipboardClicked: (String) -> Unit,
    scanClicked: (Int) -> Unit,
    openLinkedAccount: (AccountModel) -> Unit,
    onSaveClicked: () -> Unit
) {
    val userSettings = LocalUserSettings.current
    val passwordConfig = userSettings.passwordConfig

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()

    var linkExpanded by rememberSaveable { mutableStateOf(false) }

    val tagList = remember(accountModel.tags) {
        accountModel.tags
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()
    }

    val platformName = providerLabel(accountModel.provider)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (compact) {
                stringResource(id = R.string.detail_compact_title, platformName)
            } else {
                stringResource(
                    id = if (accountModel.id == null) R.string.create_account else R.string.edit_account
                )
            },
            style = GlassType.PanelTitle
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (compact) {
                stringResource(id = R.string.detail_compact_subtitle, platformName)
            } else {
                stringResource(id = R.string.detail_panel_subtitle)
            },
            style = GlassType.PanelSubtitle
        )

        Spacer(modifier = Modifier.height(26.dp))

        if (compact) {
            // compact：只有账号与密码。字段名本身就是标题，所以不再叠一层分组标题
            GlassTextField(
                label = stringResource(id = R.string.detail_compact_account),
                value = accountModel.username,
                onValueChange = {
                    updateAccountModel(accountModel.copy(username = it))
                },
                testTag = "username",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                trailing = {
                    CopyTrailing(
                        value = accountModel.username,
                        onClick = copyToClipboardClicked
                    )
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            GlassTextField(
                label = stringResource(id = R.string.password),
                value = accountModel.password,
                onValueChange = {
                    updateAccountModel(accountModel.copy(password = it))
                },
                testTag = "password",
                singleLine = true,
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallIconAction(
                            icon = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                            onClick = { passwordVisible = !passwordVisible }
                        )
                        CopyTrailing(
                            value = accountModel.password,
                            onClick = copyToClipboardClicked
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassChip(
                    text = stringResource(id = R.string.detail_generate_password),
                    icon = Icons.Rounded.Refresh,
                    onClick = {
                        updateAccountModel(
                            accountModel.copy(
                                password = PasswordGenerator(passwordConfig).generatePassword()
                            )
                        )
                    }
                )
                GlassChip(
                    text = stringResource(id = R.string.detail_scan_fill),
                    icon = Icons.Rounded.Password,
                    onClick = { scanClicked(ScannerType.Password) }
                )
            }
        } else {
            GlassSection(title = stringResource(id = R.string.detail_section_account)) {
                GlassTextField(
                    label = stringResource(id = R.string.account_name),
                    value = accountModel.title,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(title = it))
                    },
                    testTag = "accountName"
                )

                GlassTextField(
                    label = stringResource(id = R.string.username_email_phone),
                    value = accountModel.username,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(username = it))
                    },
                    testTag = "username",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    trailing = {
                        CopyTrailing(value = accountModel.username, onClick = copyToClipboardClicked)
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            GlassSection(title = stringResource(id = R.string.detail_section_credentials)) {
                GlassTextField(
                    label = stringResource(id = R.string.password),
                    value = accountModel.password,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(password = it))
                    },
                    testTag = "password",
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SmallIconAction(
                                icon = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                onClick = { passwordVisible = !passwordVisible }
                            )
                            CopyTrailing(
                                value = accountModel.password,
                                onClick = copyToClipboardClicked
                            )
                        }
                    }
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassChip(
                        text = stringResource(id = R.string.detail_generate_password),
                        icon = Icons.Rounded.Refresh,
                        onClick = {
                            updateAccountModel(
                                accountModel.copy(
                                    password = PasswordGenerator(passwordConfig).generatePassword()
                                )
                            )
                        }
                    )
                    GlassChip(
                        text = stringResource(id = R.string.detail_scan_fill),
                        icon = Icons.Rounded.Password,
                        onClick = { scanClicked(ScannerType.Password) }
                    )
                }

                GlassTextField(
                    label = stringResource(id = R.string.secret_key),
                    value = accountModel.secret,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(secret = it))
                    },
                    testTag = "secretKey",
                    trailing = {
                        SmallIconAction(
                            icon = Icons.Rounded.QrCode2,
                            contentDescription = stringResource(id = R.string.scan_password),
                            onClick = { scanClicked(ScannerType.Secret) }
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 链接：胶囊 + 下拉箭头，展开后是同一平台下的其他账户
            GlassSection(title = stringResource(id = R.string.detail_section_links)) {
                GlassDisclosureChip(
                    text = if (accountModel.provider.isNullOrBlank()) {
                        stringResource(id = R.string.detail_link_unlinked)
                    } else {
                        platformName
                    },
                    expanded = linkExpanded,
                    icon = Icons.Rounded.Link,
                    onClick = { linkExpanded = !linkExpanded }
                )

                AnimatedVisibility(
                    visible = linkExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    if (linkedAccounts.isEmpty()) {
                        Text(
                            text = if (accountModel.provider.isNullOrBlank()) {
                                stringResource(id = R.string.detail_link_hint)
                            } else {
                                stringResource(id = R.string.detail_link_only_self)
                            },
                            style = GlassType.FieldLabel
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            linkedAccounts.forEach { linked ->
                                GlassChip(
                                    text = listOfNotNull(linked.title, linked.username)
                                        .joinToString(" · "),
                                    onClick = { openLinkedAccount(linked) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            GlassSection(title = stringResource(id = R.string.detail_section_more)) {
                GlassTextField(
                    label = stringResource(id = R.string.website_url_optional),
                    value = accountModel.site,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(site = it))
                    },
                    hint = "https://",
                    testTag = "website",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    trailing = {
                        CopyTrailing(value = accountModel.site, onClick = copyToClipboardClicked)
                    }
                )

                // 附注（notes）已按需求去掉输入入口；字段保留，旧数据不丢也不影响备份

                // 原「标签」分组的自由标签挪到这里，主页按 tag 筛选仍可用
                GlassTextField(
                    label = stringResource(id = R.string.tags_comma_separated_optional),
                    value = accountModel.tags,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(tags = it))
                    },
                    testTag = "tags"
                )

                if (tagList.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tagList.forEach { tag ->
                            GlassChip(
                                text = tag,
                                icon = Icons.Rounded.Close,
                                onClick = {
                                    val remaining = tagList - tag
                                    updateAccountModel(
                                        accountModel.copy(
                                            tags = remaining.joinToString(",").ifEmpty { null }
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        GlassPrimaryButton(
            text = stringResource(id = R.string.detail_save_account),
            modifier = Modifier.testTag("save"),
            onClick = onSaveClicked
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CopyTrailing(value: String?, onClick: (String) -> Unit) {
    if (value.isNullOrBlank()) {
        return
    }
    SmallIconAction(
        icon = Icons.Rounded.ContentCopy,
        contentDescription = "复制到剪贴板",
        onClick = { onClick(value) }
    )
}

@Composable
private fun SmallIconAction(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(start = 6.dp)
            .size(28.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(17.dp),
            tint = GlassColors.TextSecondary
        )
    }
}

@Composable
private fun QrCodeDialog(imageBitmap: ImageBitmap?, onDismiss: () -> Unit) {
    var download by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, GlassShapes.PanelCorner)
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "二维码",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = GlassColors.TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = null,
                        modifier = Modifier.size(180.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassChip(
                        text = "下载二维码",
                        modifier = Modifier.weight(1f),
                        onClick = { download = true }
                    )
                    GlassChip(
                        text = stringResource(id = R.string.cancel),
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    )
                }
            }
        }

        if (download && imageBitmap != null) {
            LaunchedEffect(imageBitmap) {
                saveQRCodeImage(context = context, imageBitmap = imageBitmap, displayName = "QRCode")
                download = false
            }
        }
    }
}

private fun saveQRCodeImage(context: Context, imageBitmap: ImageBitmap, displayName: String) {
    val currentTimeMillis = System.currentTimeMillis()
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date(currentTimeMillis))

    val fileName = "$displayName-$timeStamp.png"
    val resolver = context.contentResolver

    val bitmap: Bitmap = imageBitmap.asAndroidBitmap()

    val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
    val image = File(imagesDir, fileName)

    try {
        val fos: OutputStream = FileOutputStream(image)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        fos.flush()
        fos.close()
        MediaStore.Images.Media.insertImage(resolver, image.absolutePath, fileName, null)
        Toast.makeText(context, "QR code saved to gallery", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "下载二维码时出错", Toast.LENGTH_SHORT).show()
    }
}
