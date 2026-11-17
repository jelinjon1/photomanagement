/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */

function submitRating(rating) {
    const gallery = PF('photoGallery');

    const currentThumbnail = gallery.jq.find(
            '.ui-galleria-thumbnail-item-current'
            );
    const currentIndex = gallery.jq
            .find('.ui-galleria-thumbnail-item')
            .index(currentThumbnail);

    if (currentIndex < 0) {
        console.error("photo index is out of bounds:", currentIndex);
        return;
    }

    console.log("rating photo:", currentIndex, "with rating:", rating);

    ratePhoto([
        {name: 'index', value: currentIndex},
        {name: 'rating', value: rating}
    ]);
}

document.addEventListener("keydown", function (event) {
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

    const rating = Number(event.key);

    if (rating < 1 || rating > 5 || !Number.isInteger(rating)) {
        return;
    }

    const buttons = document.querySelectorAll(
            "#rating-form .rating-button.rating-" + rating
            );

    const visibleButton = Array.from(buttons).find(
            button => button.offsetParent !== null
    );

    if (visibleButton) {
        event.preventDefault();
        visibleButton.click();
    }
});