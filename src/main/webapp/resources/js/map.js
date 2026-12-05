/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/ClientSide/javascript.js to edit this template
 */
function initPhotoMap() {
    var el = document.getElementById("photo-map");
//    if (!el || el._leaflet_id) { return; }
    console.log('map init');
    
    delete L.Icon.Default.prototype._getIconUrl;
    L.Icon.Default.mergeOptions({
        iconUrl: el.dataset.icon,
        iconRetinaUrl: el.dataset.icon2x,
        shadowUrl: el.dataset.shadow
    });

    var points = JSON.parse(el.dataset.points || "[]");
    console.log(points);
    
    // at or above this zoom, show pins, TODO change to ~13 later
    var PIN_ZOOM = 13;


    // start near Praha
    var map = L.map(el).setView([50.09, 14.42], 8);
    
    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "&copy; OpenStreetMap contributors",
    }).addTo(map);

    var heat = L.heatLayer(
        points.map((p) => [p.lat, p.lng, 1]),
        { radius: 25,
            blur: 20,
            max: 10.0,
            maxZoom: 12,
            minOpacity: 0.3,
            gradient: {0.2: 'blue', 0.5: 'lime', 0.8: 'yellow', 1.0: 'red' }
        },
    );
    
    var pins = L.markerClusterGroup({
        maxClusterRadius: 50,
        showCoverageOnHover: false,
        spiderfyOnZoom: true
    });
    
    points.forEach(function (p) {
        var marker = L.marker([p.lat, p.lng]);
        marker.bindPopup(function () { return buildPopup(p); }, { minWidth: 160 });
        
        pins.addLayer(marker);
    })
    
    function update() {
        if (map.getZoom() >= PIN_ZOOM) {
            if (map.hasLayer(heat))
                map.removeLayer(heat);
            if (!map.hasLayer(pins))
                map.addLayer(pins);
        } else {
            if (map.hasLayer(pins))
                map.removeLayer(pins);
            if (!map.hasLayer(heat))
                map.addLayer(heat);
        }
    }

    map.on("zoomend", update);

    if (points.length) {
        map.fitBounds(
            points.map((p) => [p.lat, p.lng]),
            { padding: [30, 30] },
        );
    } else {
        map.setView([49.82, 18.26], 8);
    }
    
    update();
    window.photoMap = map;
}

if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initPhotoMap);
} else {
    initPhotoMap();
}

function buildPopup(p) {
    var box = document.createElement('div');
    box.className = 'photo-popup';

    var link = document.createElement('a');
    link.href = 'photo.xhtml?id=' + encodeURIComponent(p.id);


    var img = document.createElement('img');
    // TODO replace with actual thumbnail
    // img.src = p.thumb;
    img.src = 'https://placehold.co/400';
    img.alt = p.title || ('Photo ' + p.id);
    link.appendChild(img);
    
    if (p.thumb) {
        
    } else {
        link.textContent = 'Photo ' + p.id;
    }
    box.appendChild(link);

    if (p.title) {
        var cap = document.createElement('div');
        cap.className = 'photo-popup-caption';
        cap.textContent = p.title;
        box.appendChild(cap);
    }
    return box;
}
