(function () {
    const departureInput = document.getElementById('departureTime');
    if (departureInput && !departureInput.value) {
        const now = new Date();
        const pad = n => String(n).padStart(2, '0');
        departureInput.value = `${now.getFullYear()}-${pad(now.getMonth()+1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`;
    }

    const form = document.getElementById('create-group-form');
    const formError = document.getElementById('form-error');
    const transportSelect = document.getElementById('transport-select');
    const seatsGroup = document.getElementById('seats-group');
    const seatsInput = document.getElementById('availableSeats');
    let leafletMap = null;
    let pickerMarker = null;
    let pickerRole = null;
    let pickerPreviousMode = null;
    let pickerConfirmedCoords = {};
    let pendingPick = null;
    const vehicleTypeGroup = document.getElementById('vehicle-type-group');
    const occupancyGroup = document.getElementById('occupancy-group');
    const TRANSIT_TYPES = ['BUS', 'TRAM', 'TRAIN'];
    function syncSeatsVisibility() {
        let transport = '';
        if (transportSelect) {
            transport = transportSelect.value;
        } else {
            const hiddenTransport = document.querySelector('input[name="transport"][type="hidden"]');
            transport = hiddenTransport ? hiddenTransport.value : '';
        }
        const isCar = transport === 'CAR';
        const isTransit = TRANSIT_TYPES.includes(transport);
        if (seatsGroup) {
            seatsGroup.hidden = !isCar;
            if (seatsInput) {
                seatsInput.required = isCar;
                if (!isCar) seatsInput.value = '';
                else if (!seatsInput.value) seatsInput.value = '3';
            }
        }
        if (vehicleTypeGroup) {
            vehicleTypeGroup.hidden = !isCar;
        }
        if (occupancyGroup) {
            occupancyGroup.hidden = !isTransit;
        }
    }
    if (transportSelect) {
        transportSelect.addEventListener('change', syncSeatsVisibility);
    }
    syncSeatsVisibility();
    form.querySelectorAll('.endpoint').forEach(setupEndpoint);
    function setupEndpoint(fieldset) {
        const role = fieldset.dataset.role;
        const radios = fieldset.querySelectorAll(`input[name="${role}Mode"]`);
        const eventPanel = fieldset.querySelector('.mode-event');
        const customPanel = fieldset.querySelector('.mode-custom');
        const mapPanel = fieldset.querySelector('.mode-map');
        if (!eventPanel || !customPanel || !mapPanel) return;
        const eventSelect = eventPanel.querySelector('select');
        const addressInput = customPanel.querySelector('.address-input');
        const latInput = customPanel.querySelector(`input[name="${role}Latitude"]`);
        const lngInput = customPanel.querySelector(`input[name="${role}Longitude"]`);
        const validateBtn = customPanel.querySelector('.validate-btn');
        const feedback = customPanel.querySelector('.address-feedback');
        const openMapBtn = mapPanel.querySelector('.open-map-btn');
        const mapSelectedAddress = mapPanel.querySelector('.map-selected-address');
        function applyMode() {
            const mode = fieldset.querySelector(`input[name="${role}Mode"]:checked`).value;
            const isEvent = mode === 'event';
            const isCustom = mode === 'custom';
            const isMap = mode === 'map';
            eventPanel.hidden = !isEvent;
            customPanel.hidden = !isCustom;
            mapPanel.hidden = !isMap;
            eventSelect.disabled = !isEvent;
            addressInput.disabled = !isCustom;
            validateBtn.disabled = !isCustom;
            if (isEvent) {
                addressInput.value = '';
                latInput.value = '';
                lngInput.value = '';
                clearFeedback();
            } else if (isCustom) {
                eventSelect.value = '';
            } else if (isMap) {
                eventSelect.value = '';
                const hasPriorSelection = latInput.value && lngInput.value;
                if (hasPriorSelection && pickerConfirmedCoords[role]) {
                    mapSelectedAddress.textContent = pickerConfirmedCoords[role].addr;
                } else {
                    mapSelectedAddress.textContent = '';
                    openMapOverlay(role);
                }
            }
        }
        function clearFeedback() {
            feedback.textContent = '';
            feedback.className = 'address-feedback';
        }
        function setFeedback(ok, text) {
            feedback.textContent = text;
            feedback.className = 'address-feedback ' + (ok ? 'ok' : 'err');
        }
        radios.forEach(r => r.addEventListener('change', applyMode));
        applyMode();
        openMapBtn.addEventListener('click', () => openMapOverlay(role));
        let validationTimeout = null;
        function autoValidate() {
            const addr = addressInput.value.trim();
            if (!addr) {
                clearFeedback();
                latInput.value = '';
                lngInput.value = '';
                return;
            }
            setFeedback(true, 'Validating…');
            fetch(`/api/geocode?address=${encodeURIComponent(addr)}`)
                .then(res => res.json())
                .then(data => {
                    if (data.valid) {
                        addressInput.value = data.address;
                        latInput.value = data.latitude;
                        lngInput.value = data.longitude;
                        setFeedback(true, `✓ ${data.address} (${data.latitude.toFixed(5)}, ${data.longitude.toFixed(5)})`);
                    } else {
                        latInput.value = '';
                        lngInput.value = '';
                        setFeedback(false, `✗ ${data.message}`);
                    }
                })
                .catch(() => {
                    setFeedback(false, '✗ Could not reach geocoding service');
                });
        }
        addressInput.addEventListener('input', () => {
            latInput.value = '';
            lngInput.value = '';
            clearFeedback();
            clearTimeout(validationTimeout);
            validationTimeout = setTimeout(autoValidate, 800);
        });
        addressInput.addEventListener('blur', () => {
            clearTimeout(validationTimeout);
            autoValidate();
        });
        validateBtn.addEventListener('click', autoValidate);
        validateBtn.style.display = 'none';
    }
    document.querySelectorAll('[data-geocode-address]').forEach(container => {
        const addr = container.dataset.geocodeAddress;
        if (!addr) return;
        const latInput = container.querySelector('input[name$="Latitude"]');
        const lonInput = container.querySelector('input[name$="Longitude"]');
        if (!latInput || !lonInput) return;
        fetch(`/api/geocode?address=${encodeURIComponent(addr)}`)
            .then(r => r.json())
            .then(data => {
                if (data.valid) {
                    latInput.value = data.latitude;
                    lonInput.value = data.longitude;
                }
            });
    });
    form.addEventListener('submit', (e) => {
        formError.hidden = true;
        formError.textContent = '';
        const startModeEl = form.querySelector('input[name="startMode"]:checked');
        const destModeEl  = form.querySelector('input[name="destMode"]:checked');
        const startMode = startModeEl ? startModeEl.value : null;
        const destMode  = destModeEl  ? destModeEl.value  : null;
        const startIsEvent = startMode === 'event' || (!startModeEl && form.querySelector('input[name="startEventId"][type="hidden"]'));
        const destIsEvent  = destMode  === 'event' || (!destModeEl  && form.querySelector('input[name="destEventId"][type="hidden"]'));
        if (!startIsEvent && !destIsEvent) {
            return reject(e, 'At least one endpoint must be an event.');
        }
        for (const role of ['start', 'dest']) {
            const modeEl = form.querySelector(`input[name="${role}Mode"]:checked`);
            if (!modeEl) {
                const latInput = form.querySelector(`input[name="${role}Latitude"]`);
                if (latInput && !latInput.value) return reject(e, 'Address is still being validated, please wait a moment and try again.');
                continue;
            }
            const mode = modeEl.value;
            if (mode === 'event') {
                const sel = form.querySelector(`select[name="${role}EventId"]`);
                if (!sel.value) return reject(e, `Please select a ${role === 'start' ? 'starting' : 'destination'} event.`);
            } else {
                const addr = form.querySelector(`input[name="${role}Address"]`).value.trim();
                const lat  = form.querySelector(`input[name="${role}Latitude"]`).value;
                if (!addr) return reject(e, `Please enter a ${role === 'start' ? 'starting' : 'destination'} address.`);
                if (!lat)  return reject(e, `Please ${mode === 'map' ? 'select a location on the map' : 'validate the address'} before submitting.`);
            }
        }
    });
    function reject(e, msg) {
        e.preventDefault();
        formError.textContent = msg;
        formError.hidden = false;
        formError.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
    function openMapOverlay(role) {
        const mapOverlay = document.getElementById('map-overlay');
        pickerRole = role;
        pickerPreviousMode = form.querySelector(`input[name="${role}Mode"]:checked`).value;
        mapOverlay.removeAttribute('hidden');
        if (!leafletMap) {
            const mapPicker = document.getElementById('map-picker');
            leafletMap = L.map(mapPicker).setView([51.2194, 4.4025], 13);
            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                attribution: '© OpenStreetMap contributors',
                maxZoom: 19
            }).addTo(leafletMap);
            leafletMap.on('click', (e) => handleMapClick(e.latlng));
        }
        if (pickerConfirmedCoords[role]) {
            const { lat, lng } = pickerConfirmedCoords[role];
            if (pickerMarker) leafletMap.removeLayer(pickerMarker);
            pickerMarker = L.marker([lat, lng]).addTo(leafletMap);
            leafletMap.setView([lat, lng], 15);
        }
        document.getElementById('map-selected-address').textContent = document.getElementById('map-selected-address').dataset.defaultText || 'Tap the map to select a location';
        document.getElementById('map-confirm-btn').disabled = true;
        pendingPick = null;
    }
    function handleMapClick(latlng) {
        if (pickerMarker) leafletMap.removeLayer(pickerMarker);
        pickerMarker = L.marker([latlng.lat, latlng.lng]).addTo(leafletMap);
        const addressEl = document.getElementById('map-selected-address');
        addressEl.textContent = 'Fetching address…';
        document.getElementById('map-confirm-btn').disabled = true;
        const url = `https://nominatim.openstreetmap.org/reverse?lat=${latlng.lat}&lon=${latlng.lng}&format=json&addressdetails=1`;
        fetch(url)
            .then(res => res.json())
            .then(data => {
                const displayName = data.display_name || `${latlng.lat.toFixed(5)}, ${latlng.lng.toFixed(5)}`;
                addressEl.textContent = displayName;
                document.getElementById('map-confirm-btn').disabled = false;
                pendingPick = { lat: latlng.lat, lng: latlng.lng, addr: displayName };
            })
            .catch(err => {
                addressEl.textContent = 'Could not resolve address';
                console.error('Nominatim error:', err);
            });
    }
    const confirmBtn = document.getElementById('map-confirm-btn');
    const cancelBtn = document.getElementById('map-cancel-btn');
    confirmBtn.addEventListener('click', () => {
        if (!pendingPick || !pickerRole) return;
        const latInput = form.querySelector(`input[name="${pickerRole}Latitude"]`);
        const lngInput = form.querySelector(`input[name="${pickerRole}Longitude"]`);
        const addressInput = form.querySelector(`input[name="${pickerRole}Address"]`);
        const mapPanel = form.querySelector(`.endpoint[data-role="${pickerRole}"] .mode-map`);
        const modeRadio = form.querySelector(`input[name="${pickerRole}Mode"][value="custom"]`);
        latInput.value = pendingPick.lat;
        lngInput.value = pendingPick.lng;
        addressInput.value = pendingPick.addr;
        mapPanel.querySelector('.map-selected-address').textContent = pendingPick.addr;
        modeRadio.checked = true;
        modeRadio.dispatchEvent(new Event('change', { bubbles: true }));
        pickerConfirmedCoords[pickerRole] = pendingPick;
        document.getElementById('map-overlay').setAttribute('hidden', '');
        pickerMarker = null;
        pendingPick = null;
        pickerRole = null;
    });
    cancelBtn.addEventListener('click', () => {
        document.getElementById('map-overlay').setAttribute('hidden', '');
        if (pickerRole) {
            const latInput = form.querySelector(`input[name="${pickerRole}Latitude"]`);
            const hasSelection = latInput.value;
            if (!hasSelection && pickerPreviousMode) {
                form.querySelector(`input[name="${pickerRole}Mode"][value="${pickerPreviousMode}"]`).checked = true;
                form.querySelector(`.endpoint[data-role="${pickerRole}"]`).dispatchEvent(new Event('change', { bubbles: true }));
            }
        }
        pickerMarker = null;
        pendingPick = null;
        pickerRole = null;
    });
})();
