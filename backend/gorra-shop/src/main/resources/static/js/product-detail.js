
document.addEventListener("DOMContentLoaded", function () {

    // OBTENER ELEMENTOS DEL HTML

    const quantityInput = document.getElementById("quantity");
    const decreaseButton = document.getElementById("decreaseQuantity");
    const increaseButton = document.getElementById("increaseQuantity");
    const subtotalElement = document.getElementById("subtotal");

    // VALIDAR QUE EXISTAN LOS ELEMENTOS

    if (!quantityInput || !decreaseButton ||
        !increaseButton || !subtotalElement) {
        return;
    }

    // OBTENER PRECIO Y STOCK

    const price = Number(subtotalElement.dataset.price);
    const minQuantity = Number(quantityInput.min);
    const maxQuantity = Number(quantityInput.max);

    // FORMATO DE MONEDA MEXICANA

    const currencyFormatter = new Intl.NumberFormat("es-MX", {
        style: "currency",
        currency: "MXN",
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });

    // ACTUALIZAR SUBTOTAL Y BOTONES

    function updateQuantity() {

        let quantity = Number(quantityInput.value);

        quantity = Math.max(
            minQuantity,
            Math.min(maxQuantity, quantity)
        );

        quantityInput.value = quantity;

        const subtotal = price * quantity;

        subtotalElement.textContent =
            currencyFormatter.format(subtotal);

        decreaseButton.disabled = quantity <= minQuantity;
        increaseButton.disabled = quantity >= maxQuantity;
    }

    // DISMINUIR CANTIDAD

    decreaseButton.addEventListener("click", function () {

        if (Number(quantityInput.value) > minQuantity) {

            quantityInput.value =
                Number(quantityInput.value) - 1;

            updateQuantity();
        }
    });

    // AUMENTAR CANTIDAD

    increaseButton.addEventListener("click", function () {

        if (Number(quantityInput.value) < maxQuantity) {

            quantityInput.value =
                Number(quantityInput.value) + 1;

            updateQuantity();
        }
    });

    // INICIALIZAR SELECTOR

    updateQuantity();

});
