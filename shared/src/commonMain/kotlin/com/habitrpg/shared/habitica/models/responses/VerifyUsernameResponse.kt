package com.habitrpg.shared.emberkeep.models.responses

class VerifyUsernameResponse {
    var isUsable: Boolean = false
    var issues = emptyList<String>()
}
