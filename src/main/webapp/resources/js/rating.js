let ratingObserver = null;

function watchGalleria() {
    const form = document.getElementsByClassName('rating-form')[0];
    if (!form || form.dataset.watched) {
        return;
    }
    form.dataset.watched = 'true';
    
    new MutationObserver(highlightRating).observe(form, {
        attributes: true,
        attributeFilter: ['class'],
        subtree: true
    });
    highlightRating();
}

new MutationObserver(watchGalleria).observe(document.body, {
    childList: true, subtree: true
});
watchGalleria();

function getRatings() {
    return Array.from(document.querySelectorAll('#photo-ratings span'))
            .map(s => parseInt(s.dataset.rating, 10) || 0);
}

function getActiveIndex() {
    const thumbs = Array.from(
        document.querySelectorAll('.rating-form .ui-galleria-thumbnail-item'));
    return thumbs.findIndex(t =>
        t.classList.contains('ui-galleria-thumbnail-item-current'));
}

function highlightRating() {
    const rating = getRatings()[getActiveIndex()] || 0;
    document.querySelectorAll('.rating-form .rating-button').forEach(btn => {
        btn.classList.toggle('active-rating', btn.classList.contains('rating-' + rating));
    });
}

function submitRating(rating) {
    const index = getActiveIndex();
    const span = document.querySelectorAll('#photo-ratings span')[index];
    if (span) {
        span.dataset.rating = rating;
    }
    highlightRating();
    

    if (index < 0) {
        console.error("photo index is out of bounds:", index);
        return;
    }

    console.log("rating photo:", index, "with rating:", rating);

    ratePhoto([
        {name: 'index', value: index},
        {name: 'rating', value: rating}
    ]);
}

function next() {
    try {
        PF('photoGallery').next();
        highlightRating();
    } catch (e) {
        console.warn('Could not move to the next photo.', e);
    }   
}

function prev() {
    try {
        PF('photoGallery').prev();
        highlightRating();
    } catch (e) {
        console.warn('Could not move to the previous photo.', e);
    }
}

function getGalleryElement() {
    var gallery = PF('photoGallery');
    return gallery && gallery.jq ? gallery.jq[0] : null;
}

//function initializeGalleryFocus() {
//    var element = getGalleryElement();
//    if (element && !element.hasAttribute('tabindex')) {
//        element.setAttribute('tabindex', '0');
//        element.setAttribute('aria-label', 'Photo-gallery. Use arrow keys to browse and numbers to rate.');
//    }
//}

document.addEventListener("keydown", function (event) {
    
    var element = getGalleryElement();
    if (!element) {
        return;
    }

    if (!element.contains(document.activeElement)) {
        return;
    }
    
    if (
            event.target.closest("input, textarea, select") ||
            event.target.isContentEditable ||
            event.ctrlKey ||
            event.altKey ||
            event.metaKey ||
            event.repeat
    ) {
        return;
    }
    
    switch (event.key) {
        case "ArrowLeft":
        case "ArrowUp":
            event.preventDefault();
            prev();
            return;
        case "ArrowRight":
        case "ArrowDown":
            event.preventDefault();
            next();
            return;
    }

    const rating = Number(event.key);
    
    if (rating < 1 || rating > 5 || !Number.isInteger(rating)) {
        return;
    }
    
    const buttons = document.querySelectorAll(".rating-" + rating);
    const visibleButton = Array.from(buttons).find(button => button.offsetParent !== null);
    if (visibleButton) {
        event.preventDefault();
        visibleButton.click();
    }
});