var modelList;

window.addEventListener("load", async function () {
    loadProductData();
});

async function loadProductData() {
    const response = await  fetch("LoadProductData");

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
//            const brandSelect = document.getElementById("brand");
//            json.brandList.forEach(item => {
//                const brandOption = document.createElement("option");
//                brandOption.value = item.id;
//                brandOption.innerHTML = item.name;
//                brandSelect.appendChild(brandOption);
//            });
//
//            const modelSelect = document.getElementById("model");
//            json.modelList.forEach(item => {
//                const modelOption = document.createElement("option");
//                modelOption.value = item.id;
//                modelOption.innerHTML = item.name;
//                modelSelect.appendChild(modelOption);
//            });

            loadSelect("brand", json.brandList, "name");
//            loadSelect("model", json.modelList, "name");
            modelList = json.modelList;
            loadSelect("storage", json.storageList, "value");
            loadSelect("color", json.colorList, "value");
            loadSelect("condition", json.qualityList, "value");

        } else {
            document.getElementById("message").innerHTML = "Unable to get products. Please try again later!";
        }
    } else {
        document.getElementById("message").innerHTML = "Unable to get products. Please try again later!";
    }

}

function loadSelect(selectId, list, property) {

    const select = document.getElementById(selectId);

    list.forEach(item => {
        const option = document.createElement("option");
        option.value = item.id;
        option.innerHTML = item[property];
        select.appendChild(option);
    });

}

function loadModels() {
    const brandId = document.getElementById("brand").value;
    const modelSelect = document.getElementById("model");
    modelSelect.length = 1; //clear the models

    modelList.forEach(item => {
        if (item.brand.id == brandId) { //if use === check the value and the data type
            const option = document.createElement("option");
            option.value = item.id;
            option.innerHTML = item.name;
            modelSelect.appendChild(option);
        }
    });
}

async function saveProduct() {

    const brandId = document.getElementById("brand").value;
    const modelId = document.getElementById("model").value;
    const title = document.getElementById("title").value;
    const description = document.getElementById("description").value;
    const storageId = document.getElementById("storage").value;
    const colorId = document.getElementById("color").value;
    const conditionId = document.getElementById("condition").value;
    const price = document.getElementById("price").value;
    const qty = document.getElementById("qty").value;
    const image1 = document.getElementById("img1").files[0];
    const image2 = document.getElementById("img2").files[0];
    const image3 = document.getElementById("img3").files[0];

    const form = new FormData();
    form.append("brandId", brandId);
    form.append("modelId", modelId);
    form.append("title", title);
    form.append("description", description);
    form.append("storageId", storageId);
    form.append("colorId", colorId);
    form.append("conditionId", conditionId);
    form.append("price", price);
    form.append("qty", qty);
    form.append("image1", image1);
    form.append("image2", image2);
    form.append("image3", image3);

    const response = await fetch(
            "SaveProduct",
            {
                method: "POST",
                body: form
            }
    );

    const popup = Notification();

    if (response.ok) {
        const json = await response.json();
        if (json.status) {

            popup.success({
                message: json.message
            });
            
            document.getElementById("brand").value = 0;
            document.getElementById("model").value = 0;
            document.getElementById("title").value = "";
            document.getElementById("description").value = "";
            document.getElementById("storage").value = 0;
            document.getElementById("color").value = 0;
            document.getElementById("condition").value = 0;
            document.getElementById("price").value = "0.00";
            document.getElementById("qty").value = 1;
            document.getElementById("img1").value = "";
            document.getElementById("img2").value = "";
            document.getElementById("img3").value = "";

        } else {
            if (json.message === "User not found. Please sign in!") {
                window.location = "sign-in.html";
            } else {
                popup.error({
                    message: json.message
                });
            }

        }
    }

}