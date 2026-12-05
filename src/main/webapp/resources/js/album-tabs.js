/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */
var viewNames = [
    "priority",
    "gallery",
    "carousel",
    "shuffle",
    "rating",
    "slideshow",
];

function updateViewUrl() {
    try {
        var index = PF("tabViewWidget").getActiveIndex();
        var url = new URL(window.location.href);
        url.searchParams.set("view", viewNames[index]);
        window.history.replaceState({}, "", url);
    } catch (e) {
        console.warn("Could not update view URL", e);
    }
}
