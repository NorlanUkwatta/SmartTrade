window.addEventListener("load", () => {
    loadData();
});

async function loadData() {
    const popup = new Notification();
    const response = await fetch("LoadData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadOption("brand", json.brandList, "name");
            loadOption("condition", json.qualityList, "value");
            loadOption("color", json.colorList, "value");
            loadOption("storage", json.storageList, "value");

            updateProductView(json);
        } else {
            popup.error({
                message: "Somthing went wrong"
            });
            window.location = "index.html"; //can show 404 page, 403 unauthorized access
        }
    } else {
        popup.error({
            message: "Somthing went wrong"
        });
//        window.location = "index.html";
    }
}

function loadOption(prefix, dataList, property) {
    let options = document.getElementById(prefix + "-options");
    let li = document.getElementById(prefix + "-li");
    options.innerHTML = "";

    dataList.forEach(item => {
        let li_clone = li.cloneNode(true); //if false just taking the list tag, if true clone the child componenet also
        if (prefix === "color") {

            li_clone.style.borderColor = "black";
            li_clone.querySelector("#" + prefix + "-a").style.backgroundColor = item[property];

        } else {

            li_clone.querySelector("#" + prefix + "-a").innerHTML = item[property];

        }

        options.appendChild(li_clone);
    });

    const all_li = document.querySelectorAll("#" + prefix + "-options li");
    all_li.forEach(list => {
        list.addEventListener("click", function () {
            all_li.forEach(y => {
                y.classList.remove("chosen");
            });
            this.classList.add("chosen");
        });
    });
}

async function searchProduct(firstResult) {

    const popup = new Notification();

    const brand_name = document.getElementById("brand-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML; //if <a>  not available or null not comming a error. Instead of that return undifined it's do ? mark

    const condition_name = document.getElementById("condition-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML;

    const color_name = document.getElementById("color-options")
            .querySelector(".chosen")?.querySelector("a").style.backgroundColor;

    const storage_value = document.getElementById("storage-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML;

    const price_range_start = $("#slider-range").slider("values", 0);//left
    const price_range_end = $("#slider-range").slider("values", 1);//right

    const sort_value = document.getElementById("st-sort").value;

    const data = {
        firstResult: firstResult,
        brandName: brand_name,
        conditionName: condition_name,
        colorName: color_name,
        storageValue: storage_value,
        priceStart: price_range_start,
        priceEnd: price_range_end,
        sortValue: sort_value
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("searchProducts",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: dataJSON
            });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json);
            updateProductView(json);
            popup.success({
                message: "Products loading successful"
            });
        } else {
            popup.error({
                message: "Somthing went wrong. Please try again later!"
            });
        }
    } else {
        popup.error({
            message: "Somthing went wrong. Please try again later!"
        });
    }

}

const st_product = document.getElementById("st-product");
let st_pagination_button = document.getElementById("st-pagination-button");
let current_page = 0;

function updateProductView(json) {
    const product_container = document.getElementById("st-product-container");
    product_container.innerHTML = "";
    json.productList.forEach(product => {
        let st_product_clone = st_product.cloneNode(true);
        st_product_clone.querySelector("#st-product-a-1").href = "single-product.html?id=" + product.id;
        st_product_clone.querySelector("#st-product-img-1").src = "product-images//" + product.id + "//image1.png";
        st_product_clone.querySelector("#st-product-add-to-cart").addEventListener(
                "click",
                (e) => {
            addToCart(product.id, 1);
            e.preventDefault(); //you can remove the href from the selected <a> tag instead of prevent default

        });

        st_product_clone.querySelector("#st-product-a-2").href = "single-product.html?id=" + product.id;
        st_product_clone.querySelector("#st-product-title-1").innerHTML = product.title;
        st_product_clone.querySelector("#st-product-price-1").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(product.price);

        product_container.appendChild(st_product_clone);
    });

    let st_pagination_container = document.getElementById("st-pagination-container");
    st_pagination_container.innerHTML = "";
    let all_product_count = json.allProductCount;
    document.getElementById("all-item-count").innerHTML = all_product_count;
    let products_per_page = 6; //all product count / product per page
    let pages = Math.ceil(all_product_count / products_per_page); //round upper integer if has decimals
    //previous-button
    if (current_page !== 0) {
        let st_pagination_button_prev_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_prev_clone.innerHTML = "Prev";
        st_pagination_button_prev_clone.addEventListener(
                "click",
                (e) => {
            current_page--;
            searchProduct(current_page * products_per_page);
        });
        st_pagination_container.appendChild(st_pagination_button_prev_clone);
    }

    //pagination-buttons

    for (let i = 0; i < pages; i++) {
        let st_pagination_button_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_clone.innerHTML = i + 1;
        st_pagination_button_clone.addEventListener(
                "click",
                (e) => {
            current_page = i;
            searchProduct(i * products_per_page);
            e.preventDefault();
        });

        if (i === Number(current_page)) {
            st_pagination_button_clone.className = "axil-btn btn btn-primary btn-lg fw-bold ml--10";
        } else {
            st_pagination_button_clone.className = "axil-btn btn btn-outline-secondary btn-lg ml--10";
        }
        st_pagination_container.appendChild(st_pagination_button_clone);
    }

    //next button
    if (current_page !== (pages - 1)) {
        let st_pagination_button_next_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_next_clone.innerHTML = "Next";
        st_pagination_button_next_clone.addEventListener(
                "click",
                (e) => {
            current_page++;
            searchProduct(current_page * products_per_page);
        });
        st_pagination_container.appendChild(st_pagination_button_next_clone);
    }

}

async function addToCart(productId, qty) {
    const popup = new Notification();
    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            popup.success({
                message: json.message
            });
        } else {
            popup.error({
                message: json.message
            });
        }

    } else {
        popup.error({
            message: "Somthing went wrong!"
        });
    }
}

