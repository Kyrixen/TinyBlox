// Sometimes the audio on web is buggged so this func unbugs it
function unlockAudio() {

    let howler = window.Howler;
    if(!howler?.ctx || howler.ctx.state === "running") return;

    howler.ctx.resume().then(() => {

        if(howler.ctx.state !== "running") return;
        howler._howls.forEach(howl => { if(howl._loop && !howl.playing()) howl.play(); });

    }).catch(error => console.warn("Failed to unlock audio!:", error));

}

window.addEventListener("pointerdown", unlockTinyBloxAudio, true);
window.addEventListener("touchend", unlockTinyBloxAudio, true);
window.addEventListener("keydown", unlockTinyBloxAudio, true);
