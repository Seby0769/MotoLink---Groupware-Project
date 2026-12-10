function deschideMeniu() 
{
    const meniu = document.querySelector(".quick-menu");

    if (meniu.style.display === "block") {
        meniu.style.display = "none";
    } else {
        meniu.style.display = "block";
    }
}

function deschideIncident() 
{
    const formular = document.querySelector(".incident-form");
    formular.style.display = "block";
}
function inchideIncident() 
{
    const formular = document.querySelector(".incident-form");
    formular.style.display = "none";
}
const formularIncident = document.querySelector(".incident-report");

if (formularIncident) 
    {
    formularIncident.addEventListener("submit", function(event) {
        event.preventDefault();

        const mesaj = document.querySelector("#mesaj-incident");
        mesaj.style.display = "block";
    });
}


const butoaneFavorite = document.querySelectorAll(".favorite-btn");

butoaneFavorite.forEach(function(buton) {
    const locatie = buton.dataset.location;
    const esteSalvat = localStorage.getItem(locatie);
    if (esteSalvat === "true") {
        buton.classList.add("saved");
        buton.textContent = "♥ Adăugat la favorite";
    }
    buton.addEventListener("click", function() {
        buton.classList.toggle("saved");

        if (buton.classList.contains("saved")) {
            buton.textContent = "♥ Adăugat la favorite";
            localStorage.setItem(locatie, "true");
        } else {
            buton.textContent = "♡ Adaugă la favorite";
            localStorage.removeItem(locatie);
        }
    });
});

const searchLocation = document.querySelector("#search-location");
const carduriFavorite = document.querySelectorAll(".favorite-card");

if (searchLocation) 
    {
    searchLocation.addEventListener("input", function() {
        const cautare = searchLocation.value.toLowerCase().trim();

        carduriFavorite.forEach(function(card) {
            const textCard = card.textContent.toLowerCase();

            if (textCard.includes(cautare)) {
                card.style.display = "";
            } else {
                card.style.display = "none";
            }
        });
    });
}

if (document.getElementById("map")) {

    // INITIALIZARE HARTA
    const map = L.map("map").setView([47.1585, 27.6014], 13);

    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: '&copy; OpenStreetMap contributors',
        maxZoom: 19
    }).addTo(map);


    // TRASEE DEMONSTRATIVE
    const routes = [
        {
            name: "Copou - Bucium",
            type: ["twisty"],
            difficulty: "mediu",
            distance: 18,
            road: "bun",
            facilities: ["parcare", "benzinarie"],
            points: [
                [47.1850, 27.5660],
                [47.1750, 27.5750],
                [47.1650, 27.5850],
                [47.1450, 27.6100]
            ]
        },
        {
            name: "Centru - Ciric",
            type: ["scenic", "parking"],
            difficulty: "incepator",
            distance: 12,
            road: "bun",
            facilities: ["parcare", "cafenea"],
            points: [
                [47.1585, 27.6014],
                [47.1700, 27.6100],
                [47.1850, 27.6250],
                [47.1950, 27.6350]
            ]
        },
        {
            name: "Iasi - Bucium",
            type: ["twisty", "scenic", "parking"],
            difficulty: "avansat",
            distance: 35,
            road: "acceptabil",
            facilities: ["parcare", "benzinarie", "cafenea"],
            points: [
                [47.1585, 27.6014],
                [47.1500, 27.6150],
                [47.1400, 27.6300],
                [47.1250, 27.6450]
            ]
        }
    ];


    // GRUP TRASEE
    const routeLayers = L.featureGroup().addTo(map);


    // ELEMENTE HTML
    const mapFilters = document.querySelectorAll(".map-filter");
    const difficultyFilters = document.querySelectorAll(".difficulty-filter");
    const roadFilters = document.querySelectorAll(".road-filter");

    const distanceFilter = document.querySelector("#distance-filter");
    const distanceValue = document.querySelector("#distance-value");

    const facilityCheckboxes = document.querySelectorAll(
        ".facility-option input"
    );

    const applyFiltersBtn = document.querySelector("#apply-filters");
    
const mapResultsCount = document.querySelector("#map-results-count");
const routeCards = document.querySelector("#route-cards");

    // VALORI INITIALE
    let selectedType = "all";
    let selectedDifficulty = "all";
    let selectedRoad = "all";
    let maxDistance = 150;


    // FUNCTIA DE AFISARE SI FILTRARE
    function afiseazaTrasee() {

        routeLayers.clearLayers();

        const selectedFacilities = Array.from(facilityCheckboxes)
            .filter(function(checkbox) {
                return checkbox.checked;
            })
            .map(function(checkbox) {
                return checkbox.value;
            });

        const filteredRoutes = routes.filter(function(route) {

            const typeMatch =
                selectedType === "all" ||
                route.type.includes(selectedType);

            const difficultyMatch =
                selectedDifficulty === "all" ||
                route.difficulty === selectedDifficulty;

            const roadMatch =
                selectedRoad === "all" ||
                route.road === selectedRoad;

            const distanceMatch =
                route.distance <= maxDistance;

            const facilitiesMatch =
                selectedFacilities.every(function(facility) {
                    return route.facilities.includes(facility);
                });

            return typeMatch &&
                difficultyMatch &&
                roadMatch &&
                distanceMatch &&
                facilitiesMatch;
        });

        routeCards.innerHTML = "";

mapResultsCount.textContent =
    "Am găsit " + filteredRoutes.length + " trasee.";

filteredRoutes.forEach(function(route) {
    const card = document.createElement("div");
    card.classList.add("route-card");

    card.innerHTML = `
        <h3>${route.name}</h3>
        <p>Distanță: ${route.distance} km</p>
        <p>Dificultate: ${route.difficulty}</p>
        <p>Asfalt: ${route.road}</p>
        <p>Facilități: ${route.facilities.join(", ")}</p>
        <button type="button" class="view-route-btn">Vezi traseul</button>
    `;

    card.querySelector(".view-route-btn").addEventListener("click", function() {
        map.fitBounds(L.polyline(route.points).getBounds(), {
            padding: [30, 30]
        });
    });

    routeCards.appendChild(card);
});
        // DESENARE TRASEE
        filteredRoutes.forEach(function(route) {

            const traseu = L.polyline(route.points, {
                color: "#E10600",
                weight: 5,
                opacity: 0.9
            }).addTo(routeLayers);

            traseu.bindPopup(
                "<strong>" + route.name + "</strong><br>" +
                "Distanță: " + route.distance + " km<br>" +
                "Dificultate: " + route.difficulty + "<br>" +
                "Asfalt: " + route.road
            );

            L.circleMarker(route.points[0], {
                radius: 6,
                color: "#FFFFFF",
                fillColor: "#E10600",
                fillOpacity: 1
            })
            .bindPopup("Început: " + route.name)
            .addTo(routeLayers);

            L.circleMarker(
                route.points[route.points.length - 1],
                {
                    radius: 6,
                    color: "#FFFFFF",
                    fillColor: "#E10600",
                    fillOpacity: 1
                }
            )
            .bindPopup("Sfârșit: " + route.name)
            .addTo(routeLayers);
        });


        // ZOOM AUTOMAT
        if (filteredRoutes.length > 0) {

            map.fitBounds(routeLayers.getBounds(), {
                padding: [30, 30]
            });

           mapResultsCount.textContent =
                "Am găsit " + filteredRoutes.length +
                " trasee potrivite criteriilor selectate.";

        } else {

            mapResultsCount.textContent =
                "Nu există trasee care să corespundă tuturor filtrelor selectate.";
        }
    }


    // FILTRE RAPIDE
    mapFilters.forEach(function(button) {

        button.addEventListener("click", function() {

            mapFilters.forEach(function(item) {
                item.classList.remove("active");
            });

            button.classList.add("active");

            selectedType = button.dataset.filter;

            afiseazaTrasee();
        });
    });


    // FILTRE DIFICULTATE
    difficultyFilters.forEach(function(button) {

        button.addEventListener("click", function() {

            difficultyFilters.forEach(function(item) {
                item.classList.remove("active");
            });

            button.classList.add("active");

            selectedDifficulty = button.dataset.difficulty;
        });
    });


    // FILTRE ASFALT
    roadFilters.forEach(function(button) {

        button.addEventListener("click", function() {

            roadFilters.forEach(function(item) {
                item.classList.remove("active");
            });

            button.classList.add("active");

            selectedRoad = button.dataset.road;
        });
    });


    // SLIDER DISTANTA
    if (distanceFilter && distanceValue) {

        distanceFilter.addEventListener("input", function() {

            maxDistance = Number(distanceFilter.value);

            distanceValue.textContent = maxDistance + " km";
        });
    }


    // BUTON APLICARE FILTRE
    if (applyFiltersBtn) {

        applyFiltersBtn.addEventListener("click", function() {

            afiseazaTrasee();
        });
    }


    // LOCALIZARE GPS
    let markerUtilizator = null;

    if (navigator.geolocation) {

        navigator.geolocation.watchPosition(

            function(position) {

                const lat = position.coords.latitude;
                const lng = position.coords.longitude;

                if (markerUtilizator === null) {

                    markerUtilizator = L.circleMarker([lat, lng], {
                        radius: 9,
                        color: "white",
                        weight: 3,
                        fillColor: "#2196F3",
                        fillOpacity: 1
                    }).addTo(map);

                    markerUtilizator.bindPopup("📍 Locația mea");

                } else {

                    markerUtilizator.setLatLng([lat, lng]);
                }
            },

            function(error) {
                console.log("Eroare GPS:", error.message);
            },

            {
                enableHighAccuracy: true,
                maximumAge: 0,
                timeout: 15000
            }
        );

    } else {

        console.log("Browserul nu suporta geolocalizarea.");
    }


    // AFISARE INITIALA
    afiseazaTrasee();

}



const editProfileBtn = document.querySelector(".edit-profile-btn");
const editProfileForm = document.querySelector("#edit-profile-form");

if (editProfileBtn && editProfileForm) {
    const displayName = document.querySelector("#display-name");
    const displayMotorcycle = document.querySelector("#display-motorcycle");
    const displayCity = document.querySelector("#display-city");
    const displayBio = document.querySelector("#display-bio");

    const profileName = document.querySelector("#profile-name");
    const profileMotorcycle = document.querySelector("#profile-motorcycle");
    const profileCity = document.querySelector("#profile-city");
    const profileBio = document.querySelector("#profile-bio");

    const savedProfile = localStorage.getItem("motolink-profile");

    if (savedProfile) {
        const profile = JSON.parse(savedProfile);

        displayName.textContent = profile.name;
        displayMotorcycle.textContent = "🏍️ " + profile.motorcycle;
        displayCity.textContent = "📍 " + profile.city;
        displayBio.textContent = profile.bio;
    }

    editProfileBtn.addEventListener("click", function() {
        editProfileForm.hidden = !editProfileForm.hidden;

        if (!editProfileForm.hidden) {
            profileName.value = displayName.textContent;
            profileMotorcycle.value = displayMotorcycle.textContent.replace("🏍️ ", "");
            profileCity.value = displayCity.textContent.replace("📍 ", "");
            profileBio.value = displayBio.textContent;
        }
    });

    editProfileForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const profile = {
            name: profileName.value.trim(),
            motorcycle: profileMotorcycle.value.trim(),
            city: profileCity.value.trim(),
            bio: profileBio.value.trim()
        };

        displayName.textContent = profile.name;
        displayMotorcycle.textContent = "🏍️ " + profile.motorcycle;
        displayCity.textContent = "📍 " + profile.city;
        displayBio.textContent = profile.bio;

        localStorage.setItem("motolink-profile", JSON.stringify(profile));

        editProfileForm.hidden = true;
    });
}
const publishBtn = document.querySelector(".publish-btn");
const postContent = document.querySelector("#post-content");
const communityFeed = document.querySelector("#community-feed");

if (publishBtn && postContent && communityFeed) {
    publishBtn.addEventListener("click", function() {
        const content = postContent.value.trim();

if (content === "" && imagePreview.hidden) {
            alert("Scrie ceva înainte de a publica!");
            return;
        }

        const post = document.createElement("div");
        post.classList.add("community-post");

        post.innerHTML = `
            <div class="post-header">
                <i data-lucide="circle-user-round"></i>
                <div>
                    <h3>Rareș</h3>
                    <span>Chiar acum</span>
                </div>
            </div>

            <p class="post-text"></p>

            <div class="post-interactions">
                <button type="button" class="like-btn">
                    <i data-lucide="heart"></i>
                    0
                </button>

                <button type="button" class="comment-btn">
                    <i data-lucide="message-circle"></i>
                    Comentează
                </button>
            </div>
        `;

        post.querySelector(".post-text").textContent = content;
        if (!imagePreview.hidden) {
    const image = document.createElement("img");

    image.src = imagePreview.src;
    image.classList.add("post-photo");

    post.querySelector(".post-text").after(image);
}
        communityFeed.prepend(post);
        postContent.value = "";
        postImage.value = "";
        imagePreview.hidden = true;
        imagePreview.removeAttribute("src");

        lucide.createIcons();
    });
    if (communityFeed) {
    communityFeed.addEventListener("click", function(event) {
        const likeBtn = event.target.closest(".like-btn");

        if (likeBtn) {
            likeBtn.classList.toggle("liked");

            if (likeBtn.classList.contains("liked")) {
                likeBtn.innerHTML = '<i data-lucide="heart"></i> 1';
            } else {
                likeBtn.innerHTML = '<i data-lucide="heart"></i> 0';
            }

            lucide.createIcons();
        }
    });
}
if (communityFeed) {
    communityFeed.addEventListener("click", function(event) {
        const commentBtn = event.target.closest(".comment-btn");

        if (commentBtn) {
            const post = commentBtn.closest(".community-post");
            const text = prompt("Scrie un comentariu:");

            if (text && text.trim() !== "") {
                const comment = document.createElement("p");

                comment.classList.add("post-comment");
                comment.textContent = "Rareș: " + text.trim();

                post.appendChild(comment);
            }
        }
    });
}
const photoBtn = document.querySelector(".photo-btn");
const postImage = document.querySelector("#post-image");
const imagePreview = document.querySelector("#image-preview");

if (photoBtn && postImage && imagePreview) {
    photoBtn.addEventListener("click", function() {
        postImage.click();
    });

    postImage.addEventListener("change", function() {
        const file = postImage.files[0];

        if (file) {
            const reader = new FileReader();

            reader.onload = function(event) {
                imagePreview.src = event.target.result;
                imagePreview.hidden = false;
            };

            reader.readAsDataURL(file);
        }
    });
}

}

const incidentOptions = document.querySelectorAll(".incident-option");
const sosLocationStatus = document.querySelector("#sos-location-status");
const sosButton = document.querySelector("#sos-button");
const sosMapLink = document.querySelector("#sos-map-link");

let incidentSelectat = "";
let locatieGPS = null;

incidentOptions.forEach(function(option) {
    option.addEventListener("click", function() {
        incidentOptions.forEach(function(item) {
            item.classList.remove("selected");
        });

        option.classList.add("selected");
        incidentSelectat = option.dataset.incident;
    });
});

if (sosLocationStatus) {
    if (navigator.geolocation) {
        sosLocationStatus.textContent = "Se identifică locația GPS...";

        navigator.geolocation.getCurrentPosition(
            function(position) {
                locatieGPS = {
                    latitudine: position.coords.latitude,
                    longitudine: position.coords.longitude
                };

                sosLocationStatus.textContent =
                    "Locație identificată: " +
                    locatieGPS.latitudine.toFixed(5) + ", " +
                    locatieGPS.longitudine.toFixed(5);

                if (sosMapLink) {
                    sosMapLink.href =
                        `https://www.google.com/maps?q=${locatieGPS.latitudine},${locatieGPS.longitudine}`;

                    sosMapLink.hidden = false;
                }
            },
            function(error) {
                sosLocationStatus.textContent =
                    "Nu s-a putut identifica locația GPS.";
            },
            {
                enableHighAccuracy: true,
                timeout: 15000,
                maximumAge: 0
            }
        );
    } else {
        sosLocationStatus.textContent =
            "Browserul nu suportă localizarea GPS.";
    }
}

if (sosButton) {
    sosButton.addEventListener("click", function() {
        if (!incidentSelectat) {
            alert("Selectează mai întâi tipul urgenței!");
            return;
        }

        if (!locatieGPS) {
            alert("Locația GPS nu este disponibilă. Apelează 112 dacă este o urgență reală.");
            return;
        }

        const confirmare = confirm(
            "Ai selectat: " + incidentSelectat +
            "\nLocație: " + locatieGPS.latitudine +
            ", " + locatieGPS.longitudine +
            "\n\nConfirmi solicitarea?"
        );

        if (confirmare) {
            alert
            (
                "Datele incidentului au fost pregătite.\n" +
                "Trimiterea alertei către prieteni necesită integrarea backendului."
            );
        }
    });
}

// =====================================
// MOTOLINK - LIVE RIDE
// =====================================

const rideToggle = document.querySelector(".ride-toggle");

const rideStorageKey = "motolink-live-ride";

function getRideState() {
    try {
        return JSON.parse(localStorage.getItem(rideStorageKey)) || {
            active: false,
            startedAt: null,
            distance: 0,
            lastPosition: null,
            path: [],
            speed: 0
        };
    } catch (error) {
        return {
            active: false,
            startedAt: null,
            distance: 0,
            lastPosition: null,
            path: [],
            speed: 0
        };
    }
}

function saveRideState(state) {
    localStorage.setItem(rideStorageKey, JSON.stringify(state));
}

let rideState = getRideState();
let rideWatchId = null;
let rideMap = null;
let rideLine = null;
let rideMarker = null;
let rideTimerInterval = null;


// SWITCH LIVE RIDE

if (rideToggle) {

    rideToggle.checked = rideState.active;

    rideToggle.addEventListener("change", function() {

        if (rideToggle.checked) {

            rideState = {
                active: true,
                startedAt: Date.now(),
                distance: 0,
                lastPosition: null,
                path: [],
                speed: 0
            };

            saveRideState(rideState);

            startRideGPS();

        } else {

            rideState.active = false;
            rideState.speed = 0;

            saveRideState(rideState);

            stopRideGPS();
        }
    });
}


// DISTANTA INTRE DOUA COORDONATE GPS

function calculateRideDistance(lat1, lon1, lat2, lon2) {

    const earthRadius = 6371000;

    const toRadians = function(value) {
        return value * Math.PI / 180;
    };

    const dLat = toRadians(lat2 - lat1);
    const dLon = toRadians(lon2 - lon1);

    const a =
        Math.sin(dLat / 2) * Math.sin(dLat / 2) +
        Math.cos(toRadians(lat1)) *
        Math.cos(toRadians(lat2)) *
        Math.sin(dLon / 2) * Math.sin(dLon / 2);

    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

    return earthRadius * c;
}


// PORNIRE GPS

function startRideGPS() {

    if (!navigator.geolocation) {
        updateRideGPSStatus("GPS indisponibil");
        return;
    }

    if (rideWatchId !== null) {
        return;
    }

    updateRideGPSStatus("Se caută GPS...");

    rideWatchId = navigator.geolocation.watchPosition(

        function(position) {

            rideState = getRideState();

            if (!rideState.active) {
                return;
            }

            const lat = position.coords.latitude;
            const lng = position.coords.longitude;

            if (position.coords.accuracy > 50) {
                updateRideGPSStatus("Semnal GPS slab");
                return;
            }

            if (rideState.lastPosition) {

                const previous = rideState.lastPosition;

                const distance = calculateRideDistance(
                    previous.lat,
                    previous.lng,
                    lat,
                    lng
                );

                // Ignoram salturile GPS nerealiste
                if (distance <= 2000) {
                    rideState.distance += distance;
                }
            }

            rideState.lastPosition = {
                lat: lat,
                lng: lng
            };

            if (rideState.path.length < 5000) {
                rideState.path.push([lat, lng]);
            }

            rideState.speed = position.coords.speed !== null
                ? Math.max(0, position.coords.speed * 3.6)
                : 0;

            saveRideState(rideState);

            updateRideGPSStatus("Activ");
            updateRideDisplay();
            updateRideMap(lat, lng);
        },

        function(error) {

            console.log("Eroare GPS Live Ride:", error.message);

            if (error.code === 1) {
                updateRideGPSStatus("Permisiune refuzată");
            } else {
                updateRideGPSStatus("GPS indisponibil");
            }
        },

        {
            enableHighAccuracy: true,
            maximumAge: 1000,
            timeout: 20000
        }
    );
}


// OPRIRE GPS

function stopRideGPS() {

    if (rideWatchId !== null) {
        navigator.geolocation.clearWatch(rideWatchId);
        rideWatchId = null;
    }

    updateRideGPSStatus("Inactiv");
    updateRideDisplay();
}


// ELEMENTE PAGINA LIVE RIDE

const rideTimerElement = document.querySelector("#ride-timer");
const rideSpeedElement = document.querySelector("#ride-speed");
const rideDistanceElement = document.querySelector("#ride-distance");
const rideGpsElement = document.querySelector("#ride-gps-status");
const rideMessageElement = document.querySelector("#ride-message");


// STATUS GPS

function updateRideGPSStatus(status) {

    if (rideGpsElement) {
        rideGpsElement.textContent = status;
    }
}


// ACTUALIZARE VALORI

function updateRideDisplay() {

    rideState = getRideState();

    if (rideSpeedElement) {
        rideSpeedElement.textContent =
            rideState.speed.toFixed(1) + " km/h";
    }

    if (rideDistanceElement) {
        rideDistanceElement.textContent =
            (rideState.distance / 1000).toFixed(2) + " km";
    }

    if (rideMessageElement) {

        rideMessageElement.textContent = rideState.active
            ? "Live Ride este activ. Cursa este înregistrată prin GPS."
            : "Activează Live Ride din pagina principală pentru a începe.";
    }
}


// CRONOMETRU

function updateRideTimer() {

    rideState = getRideState();

    if (!rideTimerElement) {
        return;
    }

    if (!rideState.active || !rideState.startedAt) {
        rideTimerElement.textContent = "00:00:00";
        return;
    }

    const seconds = Math.floor(
        (Date.now() - rideState.startedAt) / 1000
    );

    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const remainingSeconds = seconds % 60;

    rideTimerElement.textContent =
        String(hours).padStart(2, "0") + ":" +
        String(minutes).padStart(2, "0") + ":" +
        String(remainingSeconds).padStart(2, "0");
}


// INITIALIZARE HARTA LIVE RIDE

if (document.querySelector("#live-ride-map") && typeof L !== "undefined") {

    rideMap = L.map("live-ride-map").setView(
        [47.1585, 27.6014],
        13
    );

    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: '&copy; OpenStreetMap contributors',
        maxZoom: 19
    }).addTo(rideMap);

    rideLine = L.polyline([], {
        color: "#E10600",
        weight: 5
    }).addTo(rideMap);

    rideState = getRideState();

    if (rideState.path && rideState.path.length > 0) {

        rideLine.setLatLngs(rideState.path);

        const lastPoint = rideState.path[rideState.path.length - 1];

        rideMarker = L.circleMarker(lastPoint, {
            radius: 8,
            color: "white",
            weight: 2,
            fillColor: "#2196F3",
            fillOpacity: 1
        }).addTo(rideMap);

        rideMap.fitBounds(rideLine.getBounds(), {
            padding: [30, 30]
        });
    }
}


// ACTUALIZARE HARTA GPS

function updateRideMap(lat, lng) {

    if (!rideMap || !rideLine) {
        return;
    }

    rideState = getRideState();

    rideLine.setLatLngs(rideState.path);

    if (rideMarker === null) {

        rideMarker = L.circleMarker([lat, lng], {
            radius: 8,
            color: "white",
            weight: 2,
            fillColor: "#2196F3",
            fillOpacity: 1
        }).addTo(rideMap);

    } else {

        rideMarker.setLatLng([lat, lng]);
    }

    rideMap.setView([lat, lng], 16);
}


// INITIALIZARE PAGINA

updateRideDisplay();
updateRideTimer();

if (rideTimerElement) {

    rideTimerInterval = setInterval(function() {
        updateRideTimer();
    }, 1000);
}

// Daca sesiunea este deja activa, continuam urmarirea GPS

if (rideState.active) {
    startRideGPS();
}
// MOTOLINK - SALVARE LIVE RIDE

(function() {

    const homeRideSwitch = document.querySelector(".ride-toggle");
    const storageKey = "motolink-live-ride";

    if (!homeRideSwitch) return;

    const savedRide = JSON.parse(
        localStorage.getItem(storageKey)
    );

    homeRideSwitch.checked = savedRide
        ? savedRide.active
        : false;

    homeRideSwitch.addEventListener("change", function() {

        const rideData = {
            active: homeRideSwitch.checked,
            startedAt: homeRideSwitch.checked
                ? (savedRide?.startedAt || Date.now())
                : null,
            distance: savedRide?.distance || 0,
            lastPosition: savedRide?.lastPosition || null,
            path: savedRide?.path || [],
            speed: savedRide?.speed || 0
        };

        localStorage.setItem(
            storageKey,
            JSON.stringify(rideData)
        );

        console.log("Live Ride salvat:", rideData);
    });

})();

const aiForm = document.querySelector("#ai-form");
const aiInput = document.querySelector("#ai-input");
const aiMessages = document.querySelector("#ai-messages");
const aiChat = document.querySelector("#ai-chat");
const aiSuggestions = document.querySelectorAll(".ai-suggestion");

if (aiForm && aiInput && aiMessages && aiChat) {

    aiSuggestions.forEach(function(button) {
        button.addEventListener("click", function() {
            aiInput.value = button.textContent.trim();
            aiInput.focus();
        });
    });

    aiForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const message = aiInput.value.trim();

        if (message === "") {
            return;
        }

        const userMessage = document.createElement("div");

        userMessage.classList.add("ai-user-message");
        userMessage.textContent = message;

        aiMessages.appendChild(userMessage);

        aiInput.value = "";

        const assistantMessage = document.createElement("div");

        assistantMessage.classList.add("ai-assistant-message");
        assistantMessage.textContent =
            "Asistentul AI nu este încă conectat la server.";

        aiMessages.appendChild(assistantMessage);

        aiChat.scrollTop = aiChat.scrollHeight;
    });
}

const savedLocations = document.querySelector("#saved-locations");

if (savedLocations) {

    fetch("favorite.html")
        .then(function(response) {
            if (!response.ok) {
                throw new Error("Pagina nu a putut fi încărcată");
            }

            return response.text();
        })
        .then(function(html) {

            const parser = new DOMParser();
            const pagina = parser.parseFromString(html, "text/html");
            const carduri = pagina.querySelectorAll(".favorite-card");

            carduri.forEach(function(card) {

                const buton = card.querySelector(".favorite-btn");
                const locatie = buton.dataset.location;

                if (localStorage.getItem(locatie) === "true") {

                    const copie = card.cloneNode(true);
                    const butonStergere = copie.querySelector(".favorite-btn");

                    butonStergere.classList.add("saved");
                    butonStergere.textContent = "♥ Elimină din favorite";

                    butonStergere.addEventListener("click", function() {

                        localStorage.removeItem(locatie);
                        copie.remove();

                        if (savedLocations.children.length === 0) {
                            savedLocations.innerHTML =
                                "<p>Nu ai încă locații favorite.</p>";
                        }
                    });

                    savedLocations.appendChild(copie);
                }
            });

            if (savedLocations.children.length === 0) {
                savedLocations.innerHTML =
                    "<p>Nu ai încă locații favorite.</p>";
            }
        })
        .catch(function() {
            savedLocations.textContent =
                "Locațiile nu au putut fi încărcate.";
        });
}


