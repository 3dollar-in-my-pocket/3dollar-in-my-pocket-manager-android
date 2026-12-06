package app.threedollars.manager.feature.storemanagement.components.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreInfoEditRulesTest {

    @Test
    fun `TH1679_TC38_스킴이_없는_SNS_주소는_https를_붙이고_http는_그대로_두고_스킴은_소문자로_바꾼다`() {
        assertEquals("https://instagram.com/abc", normalizeSnsUrl(" instagram.com/abc "))
        assertEquals("http://blog.naver.com/abc", normalizeSnsUrl("http://blog.naver.com/abc"))
        assertEquals("https://instagram.com/abc", normalizeSnsUrl("HTTPS://instagram.com/abc"))
        assertEquals("", normalizeSnsUrl("   "))
    }

    @Test
    fun `TH1679_TC41_SNS는_서버_최대_길이_300자까지_입력되고_제한보다_긴_기존_값도_줄일_수_있다`() {
        val existing66 = "https://www.instagram.com/threedollars_store?igshid=abcdefghijklm"
        val limit300 = "a".repeat(SNS_URL_MAX_LENGTH)

        assertTrue(acceptsTextInput(newText = existing66 + "x", currentText = existing66, maxLength = SNS_URL_MAX_LENGTH))
        assertTrue(acceptsTextInput(newText = limit300, currentText = limit300.dropLast(1), maxLength = SNS_URL_MAX_LENGTH))
        assertFalse(acceptsTextInput(newText = limit300 + "a", currentText = limit300, maxLength = SNS_URL_MAX_LENGTH))
        assertTrue(acceptsTextInput(newText = existing66.dropLast(1), currentText = existing66, maxLength = 50))
        assertFalse(acceptsTextInput(newText = existing66 + "x", currentText = existing66, maxLength = 50))
    }

    @Test
    fun `TH1679_TC41_https를_붙인_뒤_300자를_넘는_SNS는_저장할_수_없지만_건드리지_않은_기존_값은_저장할_수_있다`() {
        val fitsAfterScheme = "a".repeat(SNS_URL_MAX_LENGTH - "https://".length)
        val overAfterScheme = fitsAfterScheme + "a"

        assertTrue(isSnsUrlSavable(current = fitsAfterScheme, original = ""))
        assertFalse(isSnsUrlSavable(current = overAfterScheme, original = ""))
        assertTrue(isSnsUrlSavable(current = overAfterScheme, original = overAfterScheme))
        assertTrue(isSnsUrlSavable(current = "", original = overAfterScheme))
    }

    @Test
    fun `TH1679_TC37_저장된_연락처를_건드리지_않으면_형식이_달라도_저장할_수_있다`() {
        assertTrue(isContactNumberSavable(current = "0505-123-4567", original = "0505-123-4567"))
        assertTrue(isContactNumberSavable(current = "", original = "010-1234-5678"))
        assertTrue(isContactNumberSavable(current = "02-123-4567", original = ""))
        assertFalse(isContactNumberSavable(current = "010-1234", original = "010-1234-5678"))
    }

    @Test
    fun `TH1679_TC38_정규화한_값이_기존과_같으면_변경으로_보지_않는다`() {
        val photos = RepresentativePhotoState.from(listOf("https://cdn/a.png"))
        val original = ProfileEditForm(name = "가게", snsUrl = normalizeSnsUrl("https://instagram.com/abc"), categoryIds = listOf("1"), contactNumber = "", photos = photos)
        val edited = original.copy(snsUrl = normalizeSnsUrl("instagram.com/abc"))

        val patch = edited.toPatch(original = original)

        assertNull(patch.snsUrl)
    }

    @Test
    fun `TH1679_TC39_사진_순서를_바꿔도_새로_올린_URL은_원래_사진_자리에_들어간다`() {
        val state = RepresentativePhotoState.from(listOf("https://cdn/a.png", "https://cdn/b.png"))
            .add(listOf("content://new1", "content://new2"))

        val reordered = state.move(fromIndex = 0, toIndex = 3)

        assertEquals(listOf("content://new2", "https://cdn/a.png", "https://cdn/b.png", "content://new1"), reordered.photos.map { it.model })
        assertEquals(
            listOf("https://cdn/new2.png", "https://cdn/a.png", "https://cdn/b.png", "https://cdn/new1.png"),
            reordered.resolveImageUrls(reordered.uploadTargets.map { "https://cdn/" + it.uri.removePrefix("content://") + ".png" }),
        )
    }

    @Test
    fun `TH1679_TC39_순서만_바꿔도_변경으로_본다`() {
        val urls = listOf("https://cdn/a.png", "https://cdn/b.png")
        val state = RepresentativePhotoState.from(urls)

        assertEquals(true, state.move(fromIndex = 0, toIndex = 1).isChangedFrom(urls))
        assertEquals(false, state.move(fromIndex = 0, toIndex = 0).isChangedFrom(urls))
    }
}
