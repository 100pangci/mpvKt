package live.mehiz.mpvkt.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrackNodeDisplayTitleTest {
  @Test
  fun `subtitle path keeps the literal filename`() {
    val track = TrackNode(1, "sub", title = "Script title", externalFilename = "/storage/emulated/0/Episode#1.ass")
    assertEquals("Episode#1.ass", track.displayTitle)
  }

  @Test
  fun `subtitle URL uses the decoded filename without query parameters`() {
    val track = TrackNode(1, "sub", externalFilename = "https://example.org/Episode%201.ass?token=123")
    assertEquals("Episode 1.ass", track.displayTitle)
  }

  @Test
  fun `subtitle descriptor uses the provider filename instead of the descriptor number`() {
    val track = TrackNode(1, "sub", title = "字幕.ass", externalFilename = "fd://134")
    assertEquals("字幕.ass", track.displayTitle)
    assertNull(track.copy(title = "134").displayTitle)
  }

  @Test
  fun `embedded subtitles and audio keep their track titles`() {
    assertEquals("Chinese", TrackNode(1, "sub", title = "Chinese").displayTitle)
    assertEquals("Japanese", TrackNode(1, "audio", title = "Japanese", externalFilename = "/audio.mka").displayTitle)
  }
}
