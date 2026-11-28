package com.yogeshpaliyal.keypass.ui.style

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yogeshpaliyal.keypass.R

/**
 * 「互联」支持的第三方平台。
 *
 * 目前图标用名称首字占位，后续接真实图标时只需把 [initial] 换成 drawable 资源即可，
 * 数据结构与数据库里的 provider key 都不用动。
 */
enum class ProviderGroup { DOMESTIC, OVERSEAS }

data class Provider(
    val key: String,
    @StringRes val labelRes: Int,
    val initial: String,
    val group: ProviderGroup
)

object Providers {

    val domestic = listOf(
        Provider("qq", R.string.provider_qq, "Q", ProviderGroup.DOMESTIC),
        Provider("wechat", R.string.provider_wechat, "微", ProviderGroup.DOMESTIC),
        Provider("baidu", R.string.provider_baidu, "百", ProviderGroup.DOMESTIC),
        Provider("douyin", R.string.provider_douyin, "抖", ProviderGroup.DOMESTIC),
        Provider("xiaomi", R.string.provider_xiaomi, "米", ProviderGroup.DOMESTIC),
        Provider("huawei", R.string.provider_huawei, "华", ProviderGroup.DOMESTIC),
        Provider("dingtalk", R.string.provider_dingtalk, "钉", ProviderGroup.DOMESTIC),
        Provider("feishu", R.string.provider_feishu, "飞", ProviderGroup.DOMESTIC),
        Provider("jd", R.string.provider_jd, "京", ProviderGroup.DOMESTIC),
        Provider("weibo", R.string.provider_weibo, "博", ProviderGroup.DOMESTIC)
    )

    val overseas = listOf(
        Provider("google", R.string.provider_google, "谷", ProviderGroup.OVERSEAS),
        Provider("apple", R.string.provider_apple, "苹", ProviderGroup.OVERSEAS),
        Provider("microsoft", R.string.provider_microsoft, "软", ProviderGroup.OVERSEAS),
        Provider("meta", R.string.provider_meta, "M", ProviderGroup.OVERSEAS),
        Provider("x", R.string.provider_x, "X", ProviderGroup.OVERSEAS),
        Provider("github", R.string.provider_github, "G", ProviderGroup.OVERSEAS)
    )

    val all = domestic + overseas

    fun byKey(key: String?): Provider? = all.firstOrNull { it.key == key }
}

/** 平台显示名；未知 key 原样返回，null 返回空串。 */
@Composable
fun providerLabel(key: String?): String {
    val provider = Providers.byKey(key)
    return if (provider != null) {
        stringResource(provider.labelRes)
    } else {
        key?.takeIf { it.isNotBlank() } ?: ""
    }
}
