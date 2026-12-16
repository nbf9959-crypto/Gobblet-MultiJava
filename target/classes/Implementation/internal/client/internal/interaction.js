const execution = () => {
    const BASEURL = "http://localhost:9914"; const SESSION = `player-${Math.floor(Math.random() * 1000)}#K`;

    const STAGES = ["initiation-screen", "registration-screen", "session-interface"];
    let current = null;

    const ENDPOINTS = ["/ping", "/register", "/join", "pair", "/quit", "/session/piece-place", "session/update"];

    let identification; 

    const initate = (id) => {
        identification = id; console.log(id); 
    }

    const stageVisibilityController = (index) => {
        if(current) {
            document.querySelector(`.${current.stage}`).classList.remove('active'); 
        }

        document.querySelector(`.${STAGES[index]}`).classList.add("active");
        current = {stage: STAGES[index]}; 
    }

    const boardPopulating = () => { 
        let board = document.querySelector(".board");
        const COUNT = 16; 

        for(let i = 0; i < COUNT; i++) {
            let block = document.createElement("div"); block.id="block";
            board.appendChild(block);
        }
    }

    const sidePopulating = () => {
        
    }

    const placement = () => { 

    }

    async function endpointTesting(payload, endpoint, POSTOPERATION=false) {
        let result; 

        if(POSTOPERATION) {
            const response = await fetch(BASEURL + endpoint, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "x-session-id": SESSION
                },
                body: payload
            });

            const text = await response.text();
            if (!response.ok) {
                throw new Error("POST /guess failed: " + response.status + " " + text);
            }

            return text;
        }

            fetch(BASEURL + endpoint, {
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    "x-session-id": SESSION
                }
            }).then((ccc) => ccc.json()).then((payload) => {
                result = payload
            });

        return result;
    }

    document.querySelector("#endpoint-collection-testing-selector").addEventListener('change', (e) => {
        let endpoint = e.target.value; 
        switch(endpoint) {
            case "/join": {
                console.log(endpointTesting(JSON.stringify({registration: "Nathaniel" + SESSION}), endpoint, true));
            }; break; 

            case "/register": {
                console.log(endpointTesting(JSON.stringify({registration: "Nathaniel" + SESSION}), endpoint, true));
            }; break;

            case "/pair": {
                console.log(endpointTesting(JSON.stringify({registration: "Nathaniel"}), endpoint, false));
            }; break;

            case "/quit": {
                console.log(endpointTesting(JSON.stringify({registration: "Nathaniel"}), endpoint, true));
            }; break;

            case "/update": {
                console.log(endpointTesting(null, endpoint, false));
            }; break;

            case "/json-response-test": {
                console.log(endpointTesting(null, endpoint, false));
            }

            case "/placement-submission": {
                let submission = {
                    id: identification, 
                    piece: "W-B-3",
                    coordinate: "0,2",
                    option: "external"
                }

                console.log(endpointTesting(JSON.stringify(submission), endpoint, true));
            }
        }
    })

    let information = JSON.stringify({registration: "Nathaniel" + SESSION}); 

    // fetch(BASEURL + "/register", {
    //         method: "POST",
    //         headers: {
    //             "Content-Type": "application/json",
    //             "x-session-id": SESSION
    //         },
    //         body: information
    //     }).then((response) => response.json()).then((payload) => {
    //         initate(payload?.assignment); 
    //     }
    // );

    const serverConnectionConfirmation = () => { 
        let text = document.querySelector("#mini-server-connector-indication"); 

        fetch(BASEURL + ENDPOINTS[0], {
                method: "GET",
                headers: {
                    "x-session-id": SESSION
                }
        }).then((result) => result.text()).then((payload) => {
            if(payload == "OK") {
                text.textContent = "Connection confirmed"; 

                setTimeout(() => {
                    stageVisibilityController(1); console.log("Proceed to next stage...");
                }, 1000); 
            } else {

            }
        });
    }

    stageVisibilityController(0);

    // boardPopulating();
    // serverConnectionConfirmation();
}

execution(); 