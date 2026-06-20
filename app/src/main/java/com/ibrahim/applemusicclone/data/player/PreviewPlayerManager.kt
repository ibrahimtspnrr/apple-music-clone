package com.ibrahim.applemusicclone.data.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.ibrahim.applemusicclone.domain.model.NowPlayingTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class RepeatMode {
    NONE, ONE, ALL
}

object PreviewPlayerManager { //uygulamanın merkezi oynatıcı yöneticisi
    //object yaptığın için uygulama genelinde tek bir playback yöneticin var.
    //Listen Now ekranı da aynı oynatıcıyı kullanıyor
    //Browse da aynı oynatıcıyı kullanıyor
    //Search de aynı oynatıcıyı kullanıyor
    //MiniPlayer da aynı state’i okuyor
    //PlayerScreen de aynı state’i okuyor
    //QueueScreen de aynı queue’yu okuyor

    private var exoPlayer: ExoPlayer? = null  //Bu Media3 ExoPlayer instance’ı.
    private val scope = CoroutineScope(Dispatchers.Main)
    private var progressJob: Job? = null
    private var appContext: Context? = null

    private val queue = mutableListOf<NowPlayingTrack>()  //şu an oynatılan aktif sıra
    private val originalQueue = mutableListOf<NowPlayingTrack>()//shuffle kapatıldığında geri dönebilmek için orijinal sıra
    private var currentIndex = -1 //Şu an queue içinde hangi index’te olduğunu tutuyor.

    private val _queueTracks = MutableStateFlow<List<NowPlayingTrack>>(emptyList())//Queue ekranı bunu kullanıyor.
    val queueTracks: StateFlow<List<NowPlayingTrack>> = _queueTracks.asStateFlow()

    private val _currentTrack = MutableStateFlow<NowPlayingTrack?>(null) //Şu an çalan şarkı.
    val currentTrack: StateFlow<NowPlayingTrack?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false) //Play mi, pause mu?
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)//Şu an şarkının neresindeyiz?
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L) //Preview kaç ms sürüyor?
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _volume = MutableStateFlow(0.82f)//Ses seviyesi
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _isShuffleOn = MutableStateFlow(false) //Karıştır açık mı?
    val isShuffleOn: StateFlow<Boolean> = _isShuffleOn.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.NONE) //Repeat none / all / one
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    //Bunların hepsi StateFlow olduğu için Compose ekranları bunları reaktif şekilde dinleyebiliyor.

    fun initialize(context: Context) {
        //ExoPlayer daha önce oluşturulmadıysa oluştur
        //context’i sakla
        //volume ayarla
        //player listener bağla
        if (exoPlayer != null) return

        appContext = context.applicationContext

        exoPlayer = ExoPlayer.Builder(context.applicationContext).build().apply {
            volume = _volume.value

            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlayingNow: Boolean) { //Şarkı oynuyor mu durdu mu bilgisi burada geliyor.
                    _isPlaying.value = isPlayingNow
                    if (isPlayingNow) { //oynuyorsa progress update başlıyor
                        startProgressUpdates()
                    } else {
                        stopProgressUpdates()  //durduysa progress update duruyor
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    val player = exoPlayer ?: return
                    _durationMs.value = if (player.duration > 0) player.duration else 0L //duration güncelleniyor

                    if (playbackState == Player.STATE_ENDED) { //şarkı biterse playNext() çağrılıyor
                        stopProgressUpdates()
                        playNext()
                    }
                }
            })
        }
    }

    fun playQueue(  //Bir ekranda bir liste şarkıdan biri seçildiğinde bu çağrılıyor.
        //lbum detail’de bir şarkıya basınca
        //Play butonuna basınca
        //Shuffle butonuna basınca
        //bu fonksiyon kullanılıyor.
        context: Context,
        tracks: List<NowPlayingTrack>,
        startIndex: Int
    ) {
        initialize(context)

        if (tracks.isEmpty()) return

        queue.clear()
        originalQueue.clear()
        queue.addAll(tracks)
        originalQueue.addAll(tracks)
        _queueTracks.value = queue.toList()
        _isShuffleOn.value = false

        currentIndex = startIndex.coerceIn(0, tracks.lastIndex)
        playCurrentFromQueue()
    }

    //Player’ı initialize ediyor .queue temizleniyor .yeni track listesi queue’ya ekleniyor
    //originalQueue’ya da aynı liste ekleniyor.shuffle kapatılıyor.currentIndex ayarlanıyor
    //playCurrentFromQueue() çağrılıyor.Yani:her playback oturumu queue mantığıyla başlıyor

    fun playPreview(context: Context, track: NowPlayingTrack) {
        playQueue(
            context = context,
            tracks = listOf(track),
            startIndex = 0
        )
    }
    //Browse veya Search gibi ekranlarda sadece tek şarkılık preview çalınacaksa bunu kullanıyorsun.

    fun playTrackAt(index: Int) {
        if (queue.isEmpty()) return
        if (index !in queue.indices) return

        currentIndex = index
        playCurrentFromQueue()
    }

    //Queue ekranında biri sıradaki şarkılardan birine bastığında bu çalışıyor.
    //index geçerli mi kontrol ediyor
    //currentIndex değişiyor
    //playCurrentFromQueue() çağrılıyor
    //Yani queue ekranında bir parçaya basmak direkt çalmayı değiştiriyor.

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }
    //Bu fonksiyon:oynuyorsa durduruyor/durmuşsa devam ettiriyor/Mini player ve player screen ikisi de bunu kullanıyor.
    //Yani iki ayrı UI aynı merkezi playback aksiyonunu çağırıyor.

    fun playNext() {
        if (queue.isEmpty()) return

        when (_repeatMode.value) {
            RepeatMode.ONE -> {  //Aynı şarkıyı başa sarıp tekrar çalıyor.
                seekTo(0L)
                exoPlayer?.play()
                return
            }
            RepeatMode.ALL -> { //Queue sonuna geldiyse başa dönüyor.
                currentIndex = if (currentIndex >= queue.lastIndex) 0 else currentIndex + 1
                playCurrentFromQueue()
            }
            RepeatMode.NONE -> { //Son şarkıdaysa duruyor, değilse sonraki şarkıya geçiyor.
                if (currentIndex >= queue.lastIndex) {
                    _isPlaying.value = false
                    _currentPositionMs.value = 0L
                    stopProgressUpdates()
                    exoPlayer?.pause()
                    return
                }
                currentIndex += 1
                playCurrentFromQueue()
            }
        }
    }

    fun playPrevious() {
        //Önce şunu kontrol ediyor:/şarkı 3 saniyeden fazla oynadıysa başa sar/değilse önceki parçaya geç
        if (queue.isEmpty()) return

        val player = exoPlayer
        if (player != null && player.currentPosition > 3000L) {
            seekTo(0L)
            return
        }

        if (currentIndex <= 0) {
            seekTo(0L)
            return
        }

        currentIndex -= 1
        playCurrentFromQueue()
    }

    fun seekTo(positionMs: Long) { //PlayerScreen’de slider ile şarkının farklı noktasına gidilince bu çalışıyor.
        exoPlayer?.seekTo(positionMs)
        _currentPositionMs.value = positionMs
    }

    fun setVolume(value: Float) { //PlayerScreen’de volume slider bunu kullanıyor.
        val safeValue = value.coerceIn(0f, 1f)
        _volume.value = safeValue
        exoPlayer?.volume = safeValue
    }

    fun toggleShuffle() {
        _isShuffleOn.value = !_isShuffleOn.value

        if (_isShuffleOn.value) {
            val currentTrack = queue.getOrNull(currentIndex) ?: return
            val rest = queue.toMutableList().also { it.removeAt(currentIndex) }.shuffled()
            queue.clear()
            queue.add(currentTrack)
            queue.addAll(rest)
            currentIndex = 0
            _queueTracks.value = queue.toList()
        } else {
            val currentTrack = queue.getOrNull(currentIndex) ?: return
            queue.clear()
            queue.addAll(originalQueue)
            currentIndex = queue.indexOfFirst { it.id == currentTrack.id }.coerceAtLeast(0)
            _queueTracks.value = queue.toList()
        }
    }
    //Shuffle açıldığında/current track korunuyor/geri kalan parçalar karıştırılıyor
    //current track başa alınıyor/kullanıcı şu an çalan parçayı kaybetmiyor.
    //Shuffle kapanınca/originalQueue geri yükleniyor/current track’in yeni index’i bulunuyor
    fun toggleRepeat() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.NONE -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.NONE
        }
    }

    fun pause() {
        exoPlayer?.pause()
    }



    private fun playCurrentFromQueue() {
        val context = appContext ?: return
        val track = queue.getOrNull(currentIndex) ?: return
        val url = track.previewUrl

        if (url.isNullOrBlank()) {
            if (currentIndex < queue.lastIndex) {
                currentIndex += 1
                playCurrentFromQueue()
            } else {
                _isPlaying.value = false
                _currentPositionMs.value = 0L
                _durationMs.value = 0L
            }
            return
        }
         initialize(context)

        _currentTrack.value = track
        _currentPositionMs.value = 0L
        _durationMs.value = 0L

        exoPlayer?.apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            play()
        }
    }
    //current track bulunuyor/preview URL var mı kontrol ediliyor/yoksa sonraki şarkıya geçmeye çalışılıyor
    //varsa MediaItem.fromUri(url) oluşturuluyor/ExoPlayer prepare + play yapıyor/_currentTrack güncelleniyor
    //pozisyon ve süre sıfırlanıyor/Bu fonksiyon aslında “aktif index’teki parçayı gerçekten çal” işini yapıyor.

    private fun startProgressUpdates() {
        stopProgressUpdates()
        progressJob = scope.launch {
            while (true) {
                val player = exoPlayer
                if (player != null) {
                    _currentPositionMs.value = player.currentPosition.coerceAtLeast(0L)
                    _durationMs.value = if (player.duration > 0) player.duration else 0L
                }
                delay(300)
            }
        }
    }
    //

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }


}