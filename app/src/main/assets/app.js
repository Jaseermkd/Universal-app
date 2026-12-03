const brands = [
    "Samsung",
    "Oppo",
    "Vivo",
    "Redmi",
    "Realme",
    "Honor",
    "Huawei",
    "Infinix",
    "Tecno",
    "OnePlus",
    "Motorola",
    "Apple"
];

const categories = [
    "Displays",
    "Batteries",
    "Screen Guards",
    "Charging Flex",
    "Back Panels",
    "Camera",
    "Speakers",
    "Charging Connectors",
    "Power Buttons",
    "Volume Buttons"
];

const models = [
    { brand: "Samsung", name: "Galaxy A15" },
    { brand: "Samsung", name: "Galaxy A25" },
    { brand: "Samsung", name: "Galaxy S24" },
    { brand: "Oppo", name: "A18" },
    { brand: "Oppo", name: "A38" },
    { brand: "Vivo", name: "Y17s" },
    { brand: "Vivo", name: "Y28" },
    { brand: "Redmi", name: "Note 13" },
    { brand: "Redmi", name: "13C" },
    { brand: "Realme", name: "C55" },
    { brand: "Infinix", name: "Hot 40" },
    { brand: "Tecno", name: "Spark 20" }
];

const brandsContainer = document.getElementById("brands");
const categoriesContainer = document.getElementById("categories");
const modelsContainer = document.getElementById("models");
const searchInput = document.getElementById("searchInput");

function showBrands() {
    brandsContainer.innerHTML = brands.map(brand =>
        `<div class="item">${brand}</div>`
    ).join("");
}

function showCategories() {
    categoriesContainer.innerHTML = categories.map(category =>
        `<div class="item">${category}</div>`
    ).join("");
}

function showModels(search = "") {
    const filtered = models.filter(item =>
        `${item.brand} ${item.name}`
            .toLowerCase()
            .includes(search.toLowerCase())
    );

    if (filtered.length === 0) {
        modelsContainer.innerHTML =
            "<div class='model'>No models found.</div>";
        return;
    }

    modelsContainer.innerHTML = filtered.map(item =>
        `<div class="model">
            <strong>${item.brand}</strong> - ${item.name}
        </div>`
    ).join("");
}

searchInput.addEventListener("input", event => {
    showModels(event.target.value);
});

showBrands();
showCategories();
showModels();
