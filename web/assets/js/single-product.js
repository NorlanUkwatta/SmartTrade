window.addEventListener("load", async () => {
    loadData();
});
async function loadData() {
    const searchParams = new URLSearchParams(window.location.search);
    if (searchParams.has("id")) {
        const productId = searchParams.get("id");
        const response = await fetch("LoadSingleProduct?id=" + productId);
        if (response.ok) {
            const json = await response.json();

            //single product images loading 
            document.getElementById("image1").src = "product-images\\" + json.product.id + "\\image1.png";
            document.getElementById("image2").src = "product-images\\" + json.product.id + "\\image2.png";
            document.getElementById("image3").src = "product-images\\" + json.product.id + "\\image3.png";
            document.getElementById("thumb-image1").src = "product-images\\" + json.product.id + "\\image1.png";
            document.getElementById("thumb-image2").src = "product-images\\" + json.product.id + "\\image2.png";
            document.getElementById("thumb-image3").src = "product-images\\" + json.product.id + "\\image3.png";
            if (json.status) {
                console.log(json);
                document.getElementById("product-title").innerHTML = json.product.title;
                document.getElementById("published-on").innerHTML = Intl.DateTimeFormat('en-US', {dateStyle: 'long'}).format();
                document.getElementById("product-price").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(json.product.price);
                document.getElementById("brand-name").innerHTML = json.product.model.brand.name;
                document.getElementById("model-name").innerHTML = json.product.model.name;
                document.getElementById("product-quality").innerHTML = json.product.quality.value;
                document.getElementById("product-stock").innerHTML = json.product.qty;
                document.getElementById("storage").innerHTML = json.product.storage.value;
                document.getElementById("description").innerHTML = json.product.description;
                //product-color

                document.getElementById("color-border").style.borderColor = "black";
                document.getElementById("color-background").style.backgroundColor = json.product.color.value;
                const addToCartMain = document.getElementById("add-to-cart-main");
                addToCartMain.addEventListener(
                        "click", (e) => {
                    addToCart(json.product.id, document.getElementById("add-to-cart-qty").value);
                    e.preventDefault();
                });

                //similar products

                let smiler_product_main = document.getElementById("smiler-product-main"); //catching ID's before empty the smiler_product_main
                let productHtml = document.getElementById("similar-product");

                smiler_product_main.innerHTML = "";
                json.productList.forEach(item => {

//                    method  -- 1

                    let productCloneHtml = productHtml.cloneNode(true);
                    productCloneHtml.querySelector("#similar-product-a1").href = "single-product.html?id=" + item.id;
                    productCloneHtml.querySelector("#similar-product-image").src = "product-images\\" + item.id + "\\image1.png";
                    productCloneHtml.querySelector("#similer-product-add-to-cart").addEventListener("click", (e) => {
                        addToCart(item.id, 1);
                        e.preventDefault(); // use this for prevent reload the page when sending like a form with data
                    });

                    productCloneHtml.querySelector("#similer-product-a2").href = "single-product.html?id=" + item.id;
                    productCloneHtml.querySelector("#similer-product-title").innerHTML = item.title;
                    productCloneHtml.querySelector("#similer-product-storage").innerHTML = item.storage.value;
                    productCloneHtml.querySelector("#similer-product-price").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.price);
                    productCloneHtml.querySelector("#similer-product-color-border").style.borderColor = "black";
                    productCloneHtml.querySelector("#similer-product-color-background").style.borderColor = item.color.value;

                    smiler_product_main.appendChild(productCloneHtml);

//                    method  -- 1




//                    method  -- 2


//                    let similerProductDesign = `<div class="slick-single-layout" id="similar-product">
//                            <div class="axil-product">
//                                <div class="thumbnail">
//                                    <a href='${"single-product.html?id=" + item.id}' id="similar-product-a1">
//                                        <img src="${'product-images\\' + item.id + '\\image1.png'}" alt="Product Images" id="similar-product-image">
//                                    </a>
//
//                                    <div class="product-hover-action">
//                                        <ul class="cart-action">
//                                            <li class="wishlist"><a href="#"><i class="far fa-heart"></i></a></li>
//                                            <li class="select-option"><a href="#" id="similer-product-add-to-cart" onclick="addToCart(${item.id}, 1)">Add to Cart</a></li>
//                                            <li class="quickview"><a href='${"single-product.html?id=" + item.id}' id="similer-product-a2"><i class="far fa-eye"></i></a></li>
//                                        </ul>
//                                    </div>
//                                </div>
//                                <div class="product-content">
//                                    <div class="inner">
//                                        <h5 class="title" id="similer-product-title"><a href="#">${item.title}</a></h5>
//                                        <p class="b2 mb--10" id="similer-product-storage">${item.storage.value}</p>
//                                        <div class="product-price-variant">
//                                            <span class="price current-price">Rs. <span class="price current-price" id="similer-product-price"> 
//                    ${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.price)}</span></span>
//                                        </div>
//                                        <div class="color-variant-wrapper">
//                                            <ul class="color-variant">
//                                                <li class="color-extra-01 active">
//                                                    <!-- color-border and color-background -->
//                                                    <span id="similer-product-color-border" style="black}"><span class="color" id="similer-product-color-background" style="${item.color.value}"></span></span> 
//                                                </li>
//                                            </ul>
//                                        </div>
//                                    </div>
//                                </div>
//                            </div>
//                        </div>`;
//
//                    smiler_product_main.innerHTML += similerProductDesign;


//                    method  -- 2


                });

                //similar products


                $('.recent-product-activation').slick({
                    infinite: true,
                    slidesToShow: 4,
                    slidesToScroll: 4,
                    arrows: true,
                    dots: false,
                    prevArrow: '<button class="slide-arrow prev-arrow"><i class="fal fa-long-arrow-left"></i></button>',
                    nextArrow: '<button class="slide-arrow next-arrow"><i class="fal fa-long-arrow-right"></i></button>',
                    responsive: [{
                            breakpoint: 1199,
                            settings: {
                                slidesToShow: 3,
                                slidesToScroll: 3
                            }

                        },
                        {
                            breakpoint: 991,
                            settings: {
                                slidesToShow: 2,
                                slidesToScroll: 2
                            }
                        },
                        {
                            breakpoint: 479,
                            settings: {
                                slidesToShow: 1,
                                slidesToScroll: 1
                            }
                        }
                    ]

                });


            } else {
                window.location = "index.html";
            }
        } else {
            window.location = "index.html";
        }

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