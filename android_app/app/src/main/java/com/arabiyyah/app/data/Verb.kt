package com.arabiyyah.app.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data model representing an Arabic verb with past (ماضٍ), present (مضارع),
 * imperative (أمر), masdar (مصدر), participles (اسم الفاعل والمفعول), root, pattern, and translation.
 */
@Serializable
data class Verb(
    @SerializedName("past")
    @SerialName("past")
    val past: String,

    @SerializedName("present")
    @SerialName("present")
    val present: String,

    @SerializedName("imperative")
    @SerialName("imperative")
    val imperative: String = "",

    @SerializedName("masdar")
    @SerialName("masdar")
    val masdar: String,

    @SerializedName("active_participle")
    @SerialName("active_participle")
    val activeParticiple: String = "",

    @SerializedName("passive_participle")
    @SerialName("passive_participle")
    val passiveParticiple: String = "",

    @SerializedName("root")
    @SerialName("root")
    val root: String = "",

    @SerializedName("meaning")
    @SerialName("meaning")
    val meaning: String,

    @SerializedName("form")
    @SerialName("form")
    val form: String
)
