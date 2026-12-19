package com.example.easysport.data.model

import androidx.annotation.DrawableRes
import com.example.easysport.R

internal data class CourtPhoto(@field:DrawableRes val cover: Int, @field:DrawableRes val thumbnail: Int)

private val football = listOf(
    CourtPhoto(R.drawable.court_football_1, R.drawable.court_football_1_thumb),
    CourtPhoto(R.drawable.court_football_2, R.drawable.court_football_2_thumb),
    CourtPhoto(R.drawable.court_football_3, R.drawable.court_football_3_thumb),
)
private val badminton = listOf(
    CourtPhoto(R.drawable.court_badminton_1, R.drawable.court_badminton_1_thumb),
    CourtPhoto(R.drawable.court_badminton_2, R.drawable.court_badminton_2_thumb),
    CourtPhoto(R.drawable.court_badminton_3, R.drawable.court_badminton_3_thumb),
)
private val pickleball = listOf(
    CourtPhoto(R.drawable.court_pickleball_1, R.drawable.court_pickleball_1_thumb),
    CourtPhoto(R.drawable.court_pickleball_2, R.drawable.court_pickleball_2_thumb),
    CourtPhoto(R.drawable.court_pickleball_3, R.drawable.court_pickleball_3_thumb),
)

private val coveredPickleball = pickleball.drop(1)

// Chọn theo mã sân để tìm kiếm, sắp xếp và cập nhật GPS không làm đổi ảnh.
internal fun courtPhoto(id: String, sport: String, indoor: Boolean): CourtPhoto? {
    val photos = when (sport.trim().lowercase()) {
        "bóng đá", "bong da", "football", "soccer" -> football
        "cầu lông", "cau long", "badminton" -> badminton
        "pickleball", "pickle" -> if (indoor) coveredPickleball else pickleball
        else -> return null
    }
    return photos[(id.hashCode() and Int.MAX_VALUE) % photos.size]
}
