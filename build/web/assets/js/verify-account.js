async function verifyAccount() {
    const verificationCode = document.getElementById("verificationCode").value;

    const verification = {
        verificationCode: verificationCode
    };

    const verificationCodeJson = JSON.stringify(verification);

    const response = await fetch(
            "VerifyAccount",
            {
                method: "POST",
                header: {
                    "Conetent-Type": "application/json"
                },

                body: verificationCodeJson
            }
    );

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            document.getElementById("message").className = "text-success";
            document.getElementById("message").innerHTML = json.message;
            setTimeout(function () {
                window.location = "index.html";
            }, 2000);
        } else {
            if (json.message === "Email not found!") {
                window.location = "sign-in.html";
            } else {
                document.getElementById("message").innerHTML = json.message;
            }
        }
    } else {
        document.getElementById("message").innerHTML = "Verification failed. please try again!";
    }

}