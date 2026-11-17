/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */
const VISIBLE_COUNT = 8;
const AUTO_DELAY = 2500;

let photos = []
let currentPhotoIndex = 0;
let autoTimer = null;
const placements = []

function randomBetween(min, max) {
    return Math.random() * (max - min) + min;
}

function applyPlacement(index) {
    if (placements[index]) {
        return;
    }
    const p = {
        x: randomBetween(-130, 130),
        y: randomBetween(-80, 80),
        rotation: randomBetween(-12, 12),
        startRotation: randomBetween(-30, 30)
    };
    placements[index] = p;

    const photo = photos[index];
    photo.style.setProperty('--x', `${p.x}px`);
    photo.style.setProperty('--y', `${p.y}px`);
    photo.style.setProperty('--rotation', `${p.rotation}deg`);
    photo.style.setProperty('--start-rotation', `${p.startRotation}deg`);
}

function render() {
    photos.forEach((photo, i) => {
        photo.classList.toggle('falling', i < currentPhotoIndex);
        photo.classList.toggle('buried', i < currentPhotoIndex - VISIBLE_COUNT);
    });

    document.getElementById('prevBtn').disabled = currentPhotoIndex === 0;
    document.getElementById('nextBtn').disabled = currentPhotoIndex >= photos.length;
    document.getElementById('photoCounter').textContent = 
            `${currentPhotoIndex} / ${photos.length}`;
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
    autoTimer = setInterval(nextPhoto, AUTO_DELAY);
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
        autoTimer = setInterval(nextPhoto, AUTO_DELAY);
    }
}

document.addEventListener('keydown', (e) => {
    if (e.key === 'ArrowRight') {
        nextPhoto();
    } else if (e.key === 'ArrowLeft') {
        prevPhoto();
    }
});

function initSlideshow() {
    stopAuto();
    currentPhotoIndex = 0;
    placements.length = 0;

    photos = Array.from(document.querySelectorAll('.photo-stack .stack-photo'));
    console.log('photos found:', photos.length);
    render();
}

// Re-initialize whenever a new .photo-stack shows up (tab load, AJAX update, etc.).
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

// TODO LEGACY, remove later
function dropNextPhoto() {
    const photos = document.querySelectorAll('.photo-stack .stack-photo');

    if (currentPhotoIndex >= photos.length) {
        return;
    }

    const photo = photos[currentPhotoIndex];

    const x = Math.random() * 100 - 50;
    const y = Math.random() * 80 - 40;
    const rotation = Math.random() * 20 - 10;

    photo.style.setProperty('--x', `${x}px`);
    photo.style.setProperty('--y', `${y}px`);
    photo.style.setProperty('--rotation', `${rotation}deg`);
    
    // each photo, its own landing spot and angle
    photo.style.setProperty('--x', `${randomBetween(-130, 130)}px`);
    photo.style.setProperty('--y', `${randomBetween(-80, 80)}px`);
    photo.style.setProperty('--rotation', `${randomBetween(-12, 12)}deg`);
    photo.style.setProperty('--start-rotation', `${randomBetween(-30, 30)}deg`);
    
    void photo.offsetWidth;

    // Trigger the animation.
    photo.classList.add('falling');

    currentPhotoIndex++;
}


