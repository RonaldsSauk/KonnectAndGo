var link = document.createElement('link');
link.rel = 'stylesheet';
link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css';
document.head.appendChild(link);

var script = document.createElement('script');
script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js';
script.onload = function () {
    var map = L.map('map', { zoomControl: false }).setView([51.2194, 4.4025], 15);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: ''
    }).addTo(map);

    var markers = [];

    function renderMapMarkers() {
        // Remove all existing markers
        markers.forEach(function(marker) {
            map.removeLayer(marker);
        });
        markers = [];

        // Group events by location
        if (window.mapEvents && Array.isArray(window.mapEvents)) {
            var locationMap = {};

            window.mapEvents.forEach(function(event) {
                if (event.location && event.location.latitude && event.location.longitude) {
                    var key = event.location.latitude + ',' + event.location.longitude;
                    if (!locationMap[key]) {
                        locationMap[key] = [];
                    }
                    locationMap[key].push(event);
                }
            });

            // Create markers for each unique location
            Object.keys(locationMap).forEach(function(key) {
                var events = locationMap[key];
                var firstEvent = events[0];

                // Create marker with emoji for single event, or number for multiple
                var markerContent = events.length > 1 ? '<span class="event-marker-count">' + events.length + '</span>' : firstEvent.eventType.emoji;
                var markerHtml = '<div style="font-size: 1.5rem; display: flex; align-items: center; justify-content: center; width: 100%; height: 100%;">' +
                                 markerContent +
                                 '</div>';

                var customIcon = L.divIcon({
                    html: markerHtml,
                    className: 'event-marker',
                    iconSize: [40, 40],
                    iconAnchor: [20, 20],
                    popupAnchor: [0, -20]
                });

                var marker = L.marker([firstEvent.location.latitude, firstEvent.location.longitude], {
                    icon: customIcon
                }).addTo(map);

                // Build popup content with all events at this location
                var popupContent = '<div style="text-align: center;">';

                events.forEach(function(event, index) {
                    popupContent += '<div class="map-event-item">' +
                                   '<div class="map-event-title">' +
                                   event.description +
                                   '</div>' +
                                   '<div class="map-event-address">' +
                                   event.location.address +
                                   '</div>' +
                                   '<a href="/map/event-direction?eventId=' + event.eventId + '" ' +
                                   'class="map-event-link">' +
                                   'View Groups' +
                                   '</a>';

                    if (index < events.length - 1) {
                        popupContent += '<div class="map-event-separator" style="margin-top: 0.75rem;"></div>';
                    }

                    popupContent += '</div>';
                });

                popupContent += '</div>';
                marker.bindPopup(popupContent);
                markers.push(marker);
            });
        }
    }

    // Initial render
    renderMapMarkers();

    // Expose refresh function globally
    window.refreshMap = function() {
        renderMapMarkers();
    };
};
document.head.appendChild(script);
