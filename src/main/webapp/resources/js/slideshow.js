/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */
const VISIBLE_COUNT = 8;
let autoDelay = 2500; //ms, controlled from settings
let tiltMax = 4; //max deg of tilt to photos, controlled from settings

let photos = []
let currentPhotoIndex = 0;
let autoTimer = null;
const placements = new Map(); //key photo id, value landing spot, survives filter changes
let snapshot = null;

function randomBetween(min, max) {
    return Math.random() * (max - min) + min;
}

function applyPlacement(index) {
    const photo = photos[index];
    const id = photo.dataset.photoId;
    console.log(photo);
    console.log(id);
    
    let p = placements.get(id);
    if (!p) {
        p = {
            x: randomBetween(-130, 130),
            y: randomBetween(-80, 80),
            tilt: randomBetween(-1, 1),
            startTilt: randomBetween(-1, 1)
        };
        placements.set(id, p);
    }
    
    photo.style.setProperty('--x', `${p.x}px`);
    photo.style.setProperty('--y', `${p.y}px`);
    photo.style.setProperty('--rotation', `${p.tilt * tiltMax}deg`);
    photo.style.setProperty('--start-rotation', `${p.startTilt * tiltMax * 7.5}deg`);
}

function render() {
    photos.forEach((photo, i) => {
        photo.classList.toggle('falling', i < currentPhotoIndex);
        photo.classList.toggle('buried', i < currentPhotoIndex - VISIBLE_COUNT);
    });

    document.getElementById('prevBtn').disabled = currentPhotoIndex === 0;
    document.getElementById('nextBtn').disabled = currentPhotoIndex >= photos.length;
    document.getElementById('photoCounter').textContent = `${currentPhotoIndex} / ${photos.length}`;
    document.getElementById('resetBtn').disabled = currentPhotoIndex == 0;
}

function nextPhoto() {
    if (currentPhotoIndex >= photos.length) {
        stopAuto();
        return;
    }

    applyPlacement(currentPhotoIndex);
    void photos[currentPhotoIndex].offsetWidth;

    currentPhotoIndex++;
    render();
    restartAutoTimer();
}

function prevPhoto() {
    if (currentPhotoIndex === 0) {
        return;
    }
    currentPhotoIndex--;
    render();
    restartAutoTimer();
}

function startAuto() {
    if (currentPhotoIndex >= photos.length) {
        return;
    }
    autoTimer = setInterval(nextPhoto, autoDelay);
    document.getElementById('autoBtn').textContent = '❚❚ Pause';
}

function stopAuto() {
    clearInterval(autoTimer);
    autoTimer = null;
    document.getElementById('autoBtn').textContent = '▶ Auto';
}

function toggleAuto() {
    if (autoTimer) {
        stopAuto();
    } else {
        startAuto();
    }
}

function restartAutoTimer() {
    if (autoTimer) {
        clearInterval(autoTimer);
        autoTimer = setInterval(nextPhoto, autoDelay);
    }
}

// SETTINGS PANEL
function updateSettingsLabels() {
    const delayLabel = document.getElementById('delayLabel');
    const tiltLabel = document.getElementById('tiltLabel');
    if (delayLabel) {
        delayLabel.textContent = `${autoDelay / 1000}s`;
    }
    if (tiltLabel) {
        tiltLabel.textContent = `${tiltMax}°`;
    }
}

function setDelay(seconds) {
    autoDelay = Number(seconds) * 1000;
    updateSettingsLabels();
    restartAutoTimer();
}

function setTilt(degrees) {
    tiltMax = Number(degrees);
    updateSettingsLabels();
    photos.forEach((photo, i) => {
        if (placements.has(photo.dataset.photoId)) {
            applyPlacement(i);
        }
    });
}

// The panel's DOM can be re-created (lazy tab), so push the JS values back into it.
function syncSettingsUi() {
    const delayInput = document.getElementById('delayInput');
    const tiltInput = document.getElementById('tiltInput');
    if (delayInput) {
        delayInput.value = autoDelay / 1000;
    }
    if (tiltInput) {
        tiltInput.value = tiltMax;
    }
    updateSettingsLabels();
}

function toggleSettings() {
    const open = document.getElementById('settingsPanel').classList.toggle('open');
    document.getElementById('settingsBtn').setAttribute('aria-expanded', open);
}

// KEEP POSITIONS ACROSS FILTER CHANGE
function snapshotPosition() {
    snapshot = {
        ids: photos.map(p => p.dataset.photoId),
        count: currentPhotoIndex,
        auto: autoTimer !== null
    };
}

function clearSnapshot() {
    snapshot = null;
}


// how many photos in new list are dropped
function resumeIndexFrom(snap) {
    const newIndexById = new Map(photos.map((p, i) => [p.dataset.photoId, i]));

    // start at the top photo OR walk back to nearest earlier that still exists
    for (let i = snap.count - 1; i >= 0; i--) {
        const pos = newIndexById.get(snap.ids[i]);
        if (pos !== undefined) {
            return pos + 1;
        }
    }
    return 0;
}

// INIT
function initSlideshow() {
    const snap = snapshot;
    snapshot = null;

    stopAuto();
    photos = Array.from(document.querySelectorAll('.photo-stack .stack-photo'));

    if (snap) {
        currentPhotoIndex = resumeIndexFrom(snap);
    } else {
        currentPhotoIndex = 0;
        placements.clear();
    }

    // restore photo stack without animations if any stack exists
    const stack = document.querySelector('.photo-stack');
    const instant = currentPhotoIndex > 0;
    if (instant) {
        stack.classList.add('instant');
        for (let i = 0; i < currentPhotoIndex; i++) {
            applyPlacement(i);
        }
    }
    render();
    // commit the instant state before re-enabling transitions
    if (instant) {
        void stack.offsetWidth;
        stack.classList.remove('instant');
    }

    syncSettingsUi();
    console.log('photos found:', photos.length);

    if (snap && snap.auto) {
        startAuto();
    }
}

let currentStack = null;

function checkForSlideshow() {
    const stack = document.querySelector('.photo-stack');
    if (stack && stack !== currentStack) {
        currentStack = stack;
        initSlideshow();
    }
}

new MutationObserver(checkForSlideshow).observe(document.body, {
    childList: true,
    subtree: true
});
checkForSlideshow();

// KEYBOARD CONTROLS and FULLSCREEN
document.addEventListener('keydown', (e) => {
    if (e.target.closest?.('input, textarea, select')) {
        console.log("prevent key event on input");
        return;
    }
    
    if (e.key === 'ArrowRight') {
        nextPhoto();
    } else if (e.key === 'ArrowLeft') {
        prevPhoto();
    } else if (event.key === "f") {
        enterFullscreen();
    } else if (e.key === 'Escape') {
        document.getElementById('settings-panel')?.classList.remove('open');
    }
});

function enterFullscreen() {
    var elem = document.getElementById("fullscreen-wrapper");
    if (elem.requestFullscreen) {
        elem.requestFullscreen();
    }
}