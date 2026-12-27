package com.example.simple_gallery.data

import kotlinx.serialization.Serializable

/**
 * @property image square avatar
 * @property preview 16:9 cover
 * @property content YouTube video id or 3D model file name, depending on [type]
 */
@Serializable
data class Channel(
    val id: Int,
    val name: String,
    val image: String,
    val preview: String,
    val channelTypeId: Int,
    val content: String,
) {
    val type: ChannelType
        get() = when (channelTypeId) {
            1 -> ChannelType.Video
            2 -> ChannelType.Model3D
            else -> ChannelType.Unknown
        }
}

enum class ChannelType { Video, Model3D, Unknown }
