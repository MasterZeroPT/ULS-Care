package ipca.healthcode.ulscare.models

import java.util.Date

data class Question (
    var id : String? = null,
    var text : String? = null,
    var byVoice : Boolean? = false,
    var answered : Boolean? = false,
    var createdAt : Date? = null,
)
