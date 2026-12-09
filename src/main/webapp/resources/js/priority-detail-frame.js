/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */
(function () {
    const DETAILS_WIDTH = 220 + 20; // --details-width + gap
    const MARGIN = 24; // photo mus keep this distance from screen edge
    const SCALE = 2; // must match the CSS scale on hover of img in photo-wrapper

    document.addEventListener('mouseover', function (e) {
        const wrapper = e.target.closest('.photo-wrapper');
        if (!wrapper) {
            return;
        }

        const rect = wrapper.getBoundingClientRect();
        const viewWidth = document.documentElement.clientWidth;
        const isLowImportance = wrapper.classList.contains('low-importance');
        const grow = isLowImportance ? rect.width * (SCALE - 1) / 2 : 0;

        let shift = 0;
        const scaledLeft = rect.left - grow;
        const scaledRight = rect.right + grow;
        if (scaledLeft < MARGIN) {
            shift = MARGIN - scaledLeft;
        } else if (scaledRight > viewWidth - MARGIN) {
            shift = (viewWidth - MARGIN) - scaledRight;
        }
        wrapper.style.setProperty('--shift-x', shift + 'px');


        const imgLeft = scaledLeft + shift;
        const imgRight = scaledRight + shift;
        const fitsRight = imgRight + DETAILS_WIDTH <= viewWidth;
        const fitsLeft = imgLeft - DETAILS_WIDTH >= 0;

        wrapper.classList.toggle('open-left', !fitsRight && fitsLeft);
        wrapper.classList.toggle('open-below', !fitsRight && !fitsLeft);
    });
})();


