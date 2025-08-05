async function signIn() {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    // Show spinner and hide main content
//    document.getElementById("spinner").style.display = "flex";
//    document.getElementById("mainPage").style.display = "none";

    const user = {
        email: email,
        password: password
    };

    const userJson = JSON.stringify(user);

    try {
        const response = await fetch("SignIn", {
            method: "POST",
            headers: { 
                "Content-Type": "application/json"
            },
            body: userJson
        });

        if (response.ok) {
            const json = await response.json();

            if (json.status) {
                if (json.message === "1") {
                    window.location = "verify-account.html";
                } else {
                    window.location = "index.html";
                }
            } else {
                document.getElementById("message").innerHTML = json.message;
            }
        } else {
            document.getElementById("message").innerHTML = "Sign in failed. Please try again!";
        }

    } catch (error) {
        console.error("Sign-in error:", error);
        document.getElementById("message").innerHTML = "An error occurred. Please try again.";
    } finally {
        // Hide spinner and show main content again
//        document.getElementById("spinner").style.display = "none";
//        document.getElementById("mainPage").style.display = "block";
    }
}


//async function authenticateUser() {
//    const response = await fetch("SignIn");
//
//    if (response.ok) {
//        const json = await response.json();
//        
//        if (json.message === "1") {
//            window.location = "index.html";
//        }
//    } else {
//        document.getElementById("message").innerHTML = "Please Sign in again!";
//    }
//}