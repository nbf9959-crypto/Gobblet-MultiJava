const execution = () => {
    const BASEURL = "http://localhost:9914"; const SESSION = `player-${Math.floor(Math.random() * 1000)}#K`;

    const STAGES = ["initiation-screen", "registration-screen", "waiting-screen", "session-interface"];
    let current = null;

    const ENDPOINTS = ["/ping", "/register", "/join", "/pair", "/quit", "/session/piece-place", "/session/update"];

    let identification; 
    let state;

    const notificationalerter = (notification, overlay=false) => {
        let component = document.querySelector(".notification-overlay"); 
        component.querySelector(".notification").textContent = notification; 

        component.classList.add("low-profile");

        component.querySelector(".close-btn").onclick = () => {
            component.classList.remove("low-profile"); 
        }

        setTimeout(() => {
            component.classList.remove("low-profile"); 
        }, 5000);
    };

    const connectionindicator = (success=false) => {
        const VISUALINDICATORS = [
            `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-check preview-icon"><path d="M20 6 9 17l-5-5"/></svg>`,
            `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-x preview-icon"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>`
        ];
            
        let indicator = document.querySelector(".connection-visual-indication"); 
        indicator.innerHTML = (success) ? VISUALINDICATORS[0] : VISUALINDICATORS[1]
    }

    const communicator = async (payload, methodType, type, endpoint, format, passover) => {
        if(payload != null && methodType == "POST") {
            fetch(BASEURL + endpoint, {
                method: methodType,
                headers: {
                    "Content-Type": type ? "application/json" : "text/plain;charset=UTF-8",
                    "x-session-id": SESSION
                },
                body: JSON.stringify(payload)
            }).then((result) => format ? result.json() : result.text()).then((data) => {
                passover(data); connectionindicator(true);
            }).catch((error) => {
                connectionindicator(false); 
                console.log(error); notificationalerter(`${error}`);
            });;

            return; 
        }

        fetch(BASEURL + endpoint, {
            method: methodType,
            headers: {
                "Content-Type": type ? "application/json" : "text/plain;charset=UTF-8",
                "x-session-id": SESSION
            }
        }).then((result) => format ? result.json() : result.text()).then((data) => {
            passover(data); connectionindicator(true);
        }).catch((error) => {
            connectionindicator(false);
            console.log(error); notificationalerter(`${error}`); console.log(error);
        });
    }

    const stageVisibilityController = (index) => {
        if(current) {
            document.querySelector(`.${current.stage}`).classList.remove('active'); 
        }

        document.querySelector(`.${STAGES[index]}`).classList.add("active");
        current = {stage: STAGES[index]}; 
    }

    const termination = () => {
        const handler = (data) => {
            if(!data?.connection) {
                identification = null; 
                
                notificationalerter("Session & registration erased!");
                document.title = `Client [no session] | Gobblet-MultiJava`;
                
                stageVisibilityController(0); serverConnectionConfirmation(); 
            }
        }

        communicator(null, "GET", "application/json", ENDPOINTS[4], true, handler);
    }

    const gobbletSessionManagement = () => {
        let selections = []; 

        const PIECECLASSIFICATION = {t:"tiny", s:"small", m:"medium", b:"big"}; 

        let currentPlayerDisplayer = document.querySelector(".underneath-information-section");

        const placement = () => { 
            let validator = (data) => {
                if (!data?.attempt) {
                    notificationalerter(data?.reason); return; 
                }

                if(data.outcome) {
                    notificationalerter(`And...${data?.id} is the winner!`); return;
                }

                communicator(null, "GET", "application/json", ENDPOINTS[6], true, updating);
            }

            let payload = {
                id: identification,
                option: selections[0].source,
                piece: selections[0].piece,
                coordinate: selections[1]
            }

            communicator(payload, "POST", "application/json", ENDPOINTS[5], true, validator);
        }

        const piececomponent = (classification, group, relevation) => {
            let template = document.createElement("template"); let structuring = `<div class="${group}-piece" draggable='true' id="${PIECECLASSIFICATION[classification.split("-")[1].toLowerCase()]}"></div>`; 
            template.innerHTML = structuring.trim();

            if(relevation == "external") {
                template.content.firstElementChild.onclick = () => {
                    selections[0] = {piece: classification, source: relevation};
                }   
            }

            return  template.content.firstElementChild; 
        }

        const boardPopulating = (board) => { 
            let element = document.querySelector(".board");

            console.log("wfw3");
            console.log(board)
            
            if(board != null) {
                element.innerHTML = '';
                console.log("triggered..."); 

                for(let r = 0; r < board.length; r++) {
                    for(let c = 0; c < board[0].length; c++) {
                        let block = document.createElement("div"); block.id="block";
                        block.onclick = () => {
                            selections[1] =`${r},${c}`; placement(); 
                        }

                        if(board[r][c] != null) {
                            block.append(piececomponent(board[r][c], (board[r][c].split("-")[0] == "W") ? "white" : "black", "internal"));
                        }

                        element.appendChild(block);
                    }
                }
            }
        }

        const sidePopulating = (sides) => {
            let group = {white: [], black: []}; 

            for (const [key, value] of Object.entries(sides)) {
                value.forEach((piece) => {
                    if(piece != null && piece.split("-")[0] == "W") {
                        group.white.push(piece);
                    } else {
                        if(piece != null) {
                           group.black.push(piece);
                        }
                    }
                })
            }

            for (const [key, value] of Object.entries(group)) {
                let side = document.querySelector(`.${key}-side`); 
                side.innerHTML = '';

                console.log(key); 

                value.forEach((piece) => {
                    document.querySelector(`.${key}-side`).append(piececomponent(piece, key, "external"));
                }); 
            }
        }

        const updating = (data) => {
            if(data?.board) {
                boardPopulating(data?.board);
                sidePopulating(data?.sides);

                currentPlayerDisplayer.children[0].textContent = `Current Turn: ${data?.turn} ${data?.turn == identification ? "[you]" : ''}`;
                notificationalerter("State updated!"); 
            }
        }; 

        const manualUpdater = () => {
            document.querySelector("#manual-game-state-updater").onclick = () => {
                communicator(null, "GET", "application/json", ENDPOINTS[6], true, updating);
            }
        }

        manualUpdater();
        communicator(null, "GET", "application/json", ENDPOINTS[6], true, updating);
    }

    const waitingQueueManaging = () => {
        let attempted = 1; 
        
        document.querySelector("#identification-displaying").textContent = `Assignment: ${identification}`;

        let status = document.querySelector("#waiting-queue-status-message"); 

        const polling = (data) => { 
            if(data?.pair) {
                stageVisibilityController(3); 
                gobbletSessionManagement();

                return; 
            }  

            if(data?.status == "WAITING") {
                notificationalerter(`Retry Attempt: ${attempted}#`);
            }

            attempted++; 
        }

        const joining = (data) => {
            if(data?.pair) {
                status.textContent = "Session paired! - proceed to next stage...";

                stageVisibilityController(3); 
                gobbletSessionManagement();

                return; 
            }  

            if(data?.status == "IDLE" || data?.status == "WAITING") {
                notificationalerter("not in session yet...");

                document.querySelector("#manual-polling").onclick = () => {
                    communicator(null, "GET", "application/json", ENDPOINTS[3], true, polling);
                }; 
            }
        }

        communicator(null, "GET", "application/json", ENDPOINTS[2], true, joining);
    }

    const registrationManaging = () => {
        let interface = document.querySelector(".registration-interface"); 

        const sessionTerminationInitiate = () => {
            let btn = document.querySelector(".right-section").children[0];

            if(btn.id = "termination-disabled") {
                btn.id = "termination"; 
                
                btn.onclick = () => {
                    termination();
                }
            }
        }

        const registrationSubmitting = (data) => {
            if(data?.registered) {
                identification = data?.assignment; 
                document.title = `Client [${identification}] | Gobblet-MultiJava`;
                
                sessionTerminationInitiate();
                stageVisibilityController(2);
                waitingQueueManaging();
            }
        }

        let entry = interface.querySelector("input");
        let submission = interface.querySelector("button"); 

        let isValid = false; 
        let inserted; 

        entry.oninput = (e) => {
            isValid = e.target.value.trim().length > 0; 
            isValid ? submission.setAttribute("id", "populated") : submission.removeAttribute("id"); 

            inserted = e.target.value.trim();
        }

        submission.onclick = () => {
            if(isValid) {
                let payload = {registration: inserted}; 
                communicator(payload, "POST", "application/json", ENDPOINTS[1], true, registrationSubmitting);
            }
        }
    }

    const serverConnectionConfirmation = () => { 
        let text = document.querySelector("#mini-server-connector-indication"); 
        let retry = document.querySelector("#connection-attempt-retry");

        let connection = async () => {
            text.textContent = "Attempting...";

            fetch(BASEURL + ENDPOINTS[0], {
                method: "GET",
                headers: {
                    "x-session-id": SESSION
                }
            }).then((result) => result.text()).then((payload) => {
                if(payload == "OK") {
                    connectionindicator(true); 
                    text.textContent = "Connection confirmed"; 

                    setTimeout(() => {
                        stageVisibilityController(1);
                        registrationManaging();
                    }, 1000); 
                } 
            }).catch(() => {
                text.textContent = "Connection failed";
                connectionindicator(false);
               
                if(getComputedStyle(retry).display == "none") {
                    retry.style.display = "block";
                }
            });
        }

        retry.onclick = () => {
            connection();
        }

        connection();
    }

    stageVisibilityController(0);
    serverConnectionConfirmation();
}

execution(); 