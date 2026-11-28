package com.yogeshpaliyal.keypass.ui.interconnect

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.yogeshpaliyal.common.AppDatabase
import com.yogeshpaliyal.common.data.AccountModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class InterconnectViewModel @Inject constructor(
    app: Application,
    appDb: AppDatabase
) : AndroidViewModel(app) {

    /** 所有已关联第三方平台的账户，按平台在 UI 侧分组 */
    val linkedAccounts: LiveData<List<AccountModel>> = appDb.getDao().getLinkedAccounts()
}
