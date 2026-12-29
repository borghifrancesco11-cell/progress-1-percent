package com.progressone.nativeapp.data

internal object KnowledgeCatalogPart1 {
    val lessons: List<KnowledgeLesson> = listOf(
        // =========================================================================
        // PHILOSOPHY (5)
        // =========================================================================
        KnowledgeLesson(
            id = "phil_control",
            discipline = KnowledgeDiscipline.PHILOSOPHY,
            readMinutes = 4,
            title = BilingualText(
                en = "Dichotomy of Control",
                it = "Dicotomia del controllo"
            ),
            hook = BilingualText(
                en = "An archer can choose the bow, study the wind, and loose the string cleanly—yet the instant the arrow leaves the fingers, a sudden gust can carry it wide. Born into slavery in Phrygia and lamed for life, the Stoic Epictetus built an entire ethic around that exact boundary.",
                it = "Un arciere può scegliere l'arco, studiare il vento e scoccare con precisione, ma nell'istante in cui la freccia lascia le dita una folata improvvisa può deviarla. Nato schiavo in Frigia e rimasto zoppo per tutta la vita, lo stoico Epitteto costruì un'intera etica proprio su quel confine."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Sharp Boundary",
                        it = "Il confine netto"
                    ),
                    body = BilingualText(
                        en = "Epictetus opens his Enchiridion by dividing reality into two baskets: what is up to us (eph' hemin) and what is not. Only our judgments, impulses, desires, and deliberate actions sit inside the first basket; reputation, wealth, health, and other people's reactions sit outside.",
                        it = "Epitteto apre il Manuale dividendo la realtà in due categorie: ciò che dipende da noi (eph' hemin) e ciò che non ne dipende. Solo i nostri giudizi, impulsi, desideri e azioni deliberate rientrano nella prima; reputazione, ricchezza, salute e reazioni altrui restano fuori."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Process Over Outcome",
                        it = "Processo prima del risultato"
                    ),
                    body = BilingualText(
                        en = "Stoicism does not counsel passivity; Antipater's archer still trains daily to hit the mark. The shift is where you stake your peace of mind: on executing the shot well rather than guaranteeing the target never moves.",
                        it = "Lo stoicismo non predica la passività: l'arciere di Antipatro si allena comunque ogni giorno per centrare il bersaglio. Ciò che cambia è dove riponi la serenità: nell'eseguire bene il tiro, non nella pretesa che il bersaglio resti fermo."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Three-Tier Audit",
                        it = "La verifica a tre livelli"
                    ),
                    body = BilingualText(
                        en = "Modern interpreters often add a middle band of partial influence—situations you can nudge without dictating. Separating total control, influence, and pure externals stops you from burning cognitive energy arguing with traffic, algorithms, or yesterday's mistakes.",
                        it = "Gli interpreti moderni aggiungono spesso una fascia intermedia di influenza parziale: situazioni su cui puoi incidere senza deciderne l'esito. Distinguere controllo totale, influenza ed eventi esterni evita di sprecare energia mentale contro il traffico, gli algoritmi o gli errori di ieri."
                    )
                )
            ),
            connection = BilingualText(
                en = "In cognitive psychology, humans routinely overestimate personal agency over random outcomes—an error cataloged among classic cognitive biases.",
                it = "In psicologia cognitiva tendiamo spesso a sovrastimare il nostro controllo sugli eventi casuali: un errore classificato tra i classici bias cognitivi."
            ),
            relatedLessonId = "psy_biases",
            quoteText = BilingualText(
                en = "Some things are in our control and others not.",
                it = "Alcune cose dipendono da noi, altre non dipendono da noi."
            ),
            quoteAuthor = "Epictetus",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "According to Epictetus's Enchiridion, which item belongs strictly inside your control?",
                        it = "Secondo il Manuale di Epitteto, quale elemento rientra strettamente sotto il tuo controllo?"
                    ),
                    options = listOf(
                        BilingualText(en = "Your public reputation", it = "La tua reputazione pubblica"),
                        BilingualText(en = "Your reasoned judgment about an event", it = "Il tuo giudizio ragionato su un evento"),
                        BilingualText(en = "The outcome of a job interview", it = "L'esito di un colloquio di lavoro")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Epictetus limits full control to internal faculties—judgments, choices, and intentions—not external results or other people's opinions.",
                        it = "Epitteto limita il controllo pieno alle facoltà interiori—giudizi, scelte e intenzioni—non ai risultati esterni o alle opinioni altrui."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the point of the Stoic archer metaphor?",
                        it = "Qual è il significato della metafora stoica dell'arciere?"
                    ),
                    options = listOf(
                        BilingualText(en = "Aiming carefully is pointless because luck rules everything", it = "Mirare con cura è inutile perché comanda solo il caso"),
                        BilingualText(en = "You should only act when success is guaranteed", it = "Bisogna agire solo quando il successo è garantito"),
                        BilingualText(en = "Measure yourself by the quality of execution, not gusts after release", it = "Valuta te stesso dalla qualità dell'esecuzione, non dalle follate dopo il tiro")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "The metaphor separates disciplined preparation and release (up to you) from flight conditions after the arrow leaves the bow (outside you).",
                        it = "La metafora separa la preparazione disciplinata e lo scocco (che dipendono da te) dalle condizioni del volo dopo il rilascio (che non dipendono da te)."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do Stoics call unchosen externals like wealth or status \"indifferents\"?",
                        it = "Perché gli stoici definiscono \"indifferenti\" beni esterni come ricchezza o status?"
                    ),
                    options = listOf(
                        BilingualText(en = "Because they cannot by themselves make a person's character good or bad", it = "Perché da soli non possono rendere buono o cattivo il carattere di una persona"),
                        BilingualText(en = "Because Stoics are forbidden from owning property or earning money", it = "Perché agli stoici è vietato possedere beni o guadagnare denaro"),
                        BilingualText(en = "Because external events have no practical effect on daily life", it = "Perché gli eventi esterni non hanno alcun effetto pratico sulla vita quotidiana")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Preferred indifferents like health or resources can be useful, yet moral excellence depends solely on how you use them.",
                        it = "Gli indifferenti preferibili come salute o risorse possono essere utili, ma l'eccellenza morale dipende solo da come li usi."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "phil_socratic",
            discipline = KnowledgeDiscipline.PHILOSOPHY,
            readMinutes = 4,
            title = BilingualText(
                en = "Socratic Method",
                it = "Metodo socratico"
            ),
            hook = BilingualText(
                en = "In fifth-century BCE Athens, generals, priests, and poets strutted through the Agora confident they understood courage, piety, and justice. Socrates claimed to know nothing—yet ten minutes of his questions left them contradicting their own definitions.",
                it = "Nell'Atene del V secolo a.C., generali, sacerdoti e poeti passeggiavano nell'Agorà convinti di sapere esattamente cosa fossero coraggio, pietà e giustizia. Socrate dichiarava di non sapere nulla, ma dieci minuti delle sue domande li lasciavano intrappolati nelle loro stesse contraddizioni."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Elenchus: Stress-Testing Claims",
                        it = "Elenchos: mettere alla prova"
                    ),
                    body = BilingualText(
                        en = "The engine of Socratic inquiry is elenchus—cross-examination. Rather than lecturing, Socrates asks an interlocutor to state a definition, then tests it against edge cases they already accept until a hidden contradiction surfaces.",
                        it = "Il motore dell'indagine socratica è l'elenchos, la confutazione dialogica. Invece di fare lezioni, Socrate chiede all'interlocutore una definizione e la mette alla prova su casi limite che questi già accetta, finché emerge una contraddizione nascosta."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Productive Aporia",
                        it = "Aporia fertile"
                    ),
                    body = BilingualText(
                        en = "Many early Platonic dialogues end in aporia: a state of honest impasse where no final formula survives. For Socrates, clearing away false certainty is a decisive gain—nobody searches for what they falsely believe they already possess.",
                        it = "Molti dialoghi giovanili di Platone terminano nell'aporia: uno stato di sincero smarrimento in cui nessuna formula regge. Per Socrate spazzare via le false certezze è una conquista decisiva: nessuno cerca ciò che crede erroneamente di possedere già."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Questions as Steelmanning",
                        it = "Domande, non trappole"
                    ),
                    body = BilingualText(
                        en = "Used poorly, rapid-fire questioning becomes courtroom gotcha. Used well in engineering reviews, medicine, or strategy, it surfaces unstated premises—\"What would have to be true for this plan to fail?\"—before reality conducts the cross-examination for you.",
                        it = "Usato male, l'interrogatorio serrato diventa un tranello da tribunale. Usato bene in ingegneria, medicina o strategia, fa emergere le premesse implicite—\"Cosa dovrebbe accadere perché questo piano fallisca?\"—prima che sia la realtà a confutarti."
                    )
                )
            ),
            connection = BilingualText(
                en = "Where classical rhetoric trains speakers to win an audience's assent, Socratic dialogue strips away polish to test whether an argument survives scrutiny.",
                it = "Mentre la retorica classica addestra a conquistare il consenso del pubblico, il dialogo socratico toglie ogni ornamento per verificare se un argomento regge all'esame."
            ),
            relatedLessonId = "lit_rhetoric",
            quoteText = BilingualText(
                en = "The unexamined life is not worth living.",
                it = "Una vita senza ricerca non è degna di essere vissuta."
            ),
            quoteAuthor = "Socrates (via Plato)",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is \"elenchus\" in Socratic philosophy?",
                        it = "Che cos'è l'\"elenchos\" nella filosofia socratica?"
                    ),
                    options = listOf(
                        BilingualText(en = "A formal lecture delivered from written notes", it = "Una lezione formale letta da appunti scritti"),
                        BilingualText(en = "A rhetorical trick to flatter an opponent", it = "Un espediente retorico per adulare un avversario"),
                        BilingualText(en = "Cross-examining a claim using the speaker's own premises to expose contradictions", it = "Esaminare una tesi usando le premesse stesse di chi parla per far emergere contraddizioni")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Elenchus tests consistency from inside an interlocutor's belief system rather than imposing outside authority.",
                        it = "L'elenchos verifica la coerenza dall'interno del sistema di credenze dell'interlocutore invece di imporre un'autorità esterna."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did Socrates value reaching \"aporia\" (impasse) at the end of a dialogue?",
                        it = "Perché Socrate attribuiva valore al raggiungimento dell'\"aporia\" a fine dialogo?"
                    ),
                    options = listOf(
                        BilingualText(en = "Recognizing ignorance removes false confidence and opens real inquiry", it = "Riconoscere la propria ignoranza dissolve la falsa sicurezza e apre la vera indagine"),
                        BilingualText(en = "It proved that objective truth does not exist", it = "Dimostrava che la verità oggettiva non esiste"),
                        BilingualText(en = "It guaranteed political victory in the Athenian assembly", it = "Garantiva la vittoria politica nell'assemblea ateniese")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Aporia strips away untested assumptions so genuine learning can begin.",
                        it = "L'aporia elimina le assunzioni mai verificate, rendendo possibile un apprendimento autentico."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which question best reflects constructive Socratic questioning in a team debate?",
                        it = "Quale domanda riflette meglio un'indagine socratica costruttiva in un dibattito di squadra?"
                    ),
                    options = listOf(
                        BilingualText(en = "Don't you agree that my proposal is obviously safer?", it = "Non sei d'accordo che la mia proposta sia palesemente più sicura?"),
                        BilingualText(en = "What assumption would need to break for this forecast to miss?", it = "Quale premessa dovrebbe venire meno perché questa previsione fallisca?"),
                        BilingualText(en = "Who is responsible for the last quarter's delay?", it = "Chi è il responsabile del ritardo dello scorso trimestre?")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Effective Socratic prompts stay non-leading and surface hidden premises that can be tested objectively.",
                        it = "Le buone domande socratiche non guidano verso una risposta predefinita, ma portano allo scoperto premesse verificabili."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "phil_occam",
            discipline = KnowledgeDiscipline.PHILOSOPHY,
            readMinutes = 3,
            title = BilingualText(
                en = "Occam's Razor",
                it = "Rasoio di Occam"
            ),
            hook = BilingualText(
                en = "In 1859, astronomers noticed Mercury's orbit drifting slightly off Newton's predictions and hypothesized an invisible planet, \"Vulcan,\" hiding near the Sun. Decades of telescope hunts found nothing—until Einstein explained the wobble with curved spacetime and zero extra planets.",
                it = "Nel 1859 gli astronomi notarono una lieve anomalia nell'orbita di Mercurio rispetto alle leggi di Newton e ipotizzarono un pianeta invisibile, \"Vulcano\", nascosto vicino al Sole. Decenni di osservazioni non trovarono nulla, finché Einstein spiegò lo scarto con lo spaziotempo curvo e nessun pianeta aggiuntivo."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Parsimony, Not Simplicity",
                        it = "Parsimonia, non semplicità"
                    ),
                    body = BilingualText(
                        en = "The fourteenth-century Franciscan logician William of Ockham argued that it is futile to invoke more entities when fewer account for the same facts. The rule does not say the simplest story is always right; it says do not multiply unproven assumptions when two theories explain the evidence equally well.",
                        it = "Il logico francescano del Trecento Guglielmo di Ockham sostenne che è inutile invocare più enti quando ne bastano meno per spiegare gli stessi fatti. La regola non dice che la storia più semplice sia sempre vera, ma vieta di moltiplicare ipotesi non provate a parità di potere esplicativo."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Equal Evidence Required",
                        it = "A parità di prove"
                    ),
                    body = BilingualText(
                        en = "Parsimony is a tie-breaker, never a substitute for data. Quantum mechanics is far more mathematically intricate than classical billiard balls, yet it wins because classical physics fails to match atomic experiments.",
                        it = "La parsimonia è un criterio di spareggio, mai un sostituto dei dati. La meccanica quantistica è matematicamente molto più complessa della fisica classica, ma prevale perché quest'ultima non riesce a riprodurre gli esperimenti atomici."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Anti-Overfitting in Science",
                        it = "Antidoto all'overfitting"
                    ),
                    body = BilingualText(
                        en = "Every extra assumption is an additional way a hypothesis can fail—and an extra knob that lets a model memorize noise instead of signal. From medical diagnosis (\"hear hoofbeats, think horses, not zebras\") to Bayesian statistics, penalizing unnecessary complexity protects predictive accuracy.",
                        it = "Ogni premessa superflua è un modo in più in cui un'ipotesi può fallire e un parametro in più che permette a un modello di memorizzare rumore invece del segnale. Dalla diagnosi medica alla statistica bayesiana, penalizzare la complessità gratuita tutela la capacità predittiva."
                    )
                )
            ),
            connection = BilingualText(
                en = "In dual-process psychology, intuitive System 1 loves dramatic, intricate narratives; Occam's razor serves as a System 2 filter that strips away unverified story layers.",
                it = "Nella psicologia dei due sistemi, il Sistema 1 intuitivo adora le trame drammatiche e articolate; il rasoio di Occam agisce come filtro del Sistema 2 per tagliare gli strati narrativi privi di prove."
            ),
            relatedLessonId = "psy_systems",
            quoteText = BilingualText(
                en = "It is futile to do with more things that which can be done with fewer.",
                it = "È inutile fare con più mezzi ciò che si può fare con meno."
            ),
            quoteAuthor = "William of Ockham",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "When does Occam's razor properly apply between two competing explanations?",
                        it = "Quando si applica correttamente il rasoio di Occam tra due spiegazioni rivali?"
                    ),
                    options = listOf(
                        BilingualText(en = "When both account for the available evidence equally well", it = "Quando entrambe spiegano altrettanto bene le prove disponibili"),
                        BilingualText(en = "Whenever one explanation uses shorter words than the other", it = "Ogni volta che una spiegazione usa parole più brevi dell'altra"),
                        BilingualText(en = "Even when the simpler model contradicts experimental measurements", it = "Anche quando il modello più semplice contraddice le misure sperimentali")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Occam's razor breaks ties in explanatory power by preferring fewer unverified assumptions; it never overrides contradictory evidence.",
                        it = "Il rasoio di Occam scioglie i pareggi di potere esplicativo preferendo meno ipotesi non provate, ma non prevale mai sulle prove contrarie."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did physicists eventually reject the hypothetical planet Vulcan?",
                        it = "Perché i fisici abbandonarono infine l'ipotesi del pianeta Vulcano?"
                    ),
                    options = listOf(
                        BilingualText(en = "Mercury stopped drifting in its orbit after 1900", it = "Mercurio smise di deviare nella sua orbita dopo il 1900"),
                        BilingualText(en = "Telescopes proved space inside Mercury's orbit was solid", it = "I telescopi dimostrarono che lo spazio interno all'orbita di Mercurio era solido"),
                        BilingualText(en = "General relativity explained the orbit accurately without an unseen planet", it = "La relatività generale spiegò l'orbita con precisione senza un pianeta invisibile")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Einstein's theory accounted for Mercury's perihelion shift alongside broader gravitational phenomena without inventing an unobserved body.",
                        it = "La teoria di Einstein spiegò la precessione del perielio di Mercurio insieme ad altri fenomeni gravitazionali senza introdurre un corpo mai osservato."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In statistical modeling, what problem mirrors violating Occam's razor?",
                        it = "Nella modellazione statistica, quale problema rispecchia la violazione del rasoio di Occam?"
                    ),
                    options = listOf(
                        BilingualText(en = "Using too large a sample size", it = "Usare un campione di dimensioni troppo grandi"),
                        BilingualText(en = "Overfitting noise with excessive free parameters", it = "Fare overfitting sul rumore aggiungendo troppi parametri liberi"),
                        BilingualText(en = "Testing predictions on unseen data", it = "Verificare le previsioni su dati mai visti")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Unnecessary parameters fit historical quirks but degrade generalization on new observations.",
                        it = "Parametri superflui si adattano alle anomalie passate ma peggiorano la capacità di generalizzare su nuovi dati."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "phil_premeditatio",
            discipline = KnowledgeDiscipline.PHILOSOPHY,
            readMinutes = 4,
            title = BilingualText(
                en = "Stoic Premeditatio",
                it = "Premeditatio malorum"
            ),
            hook = BilingualText(
                en = "In 64 CE, a sudden fire reduced the thriving Roman city of Lugdunum to ashes in a single night. Writing to his friend Lucilius, Seneca asked why fortune breaks us so easily: not because disasters are rare, he argued, but because we insist on treating every setback as impossible until it lands.",
                it = "Nel 64 d.C. un incendio improvviso ridusse in cenere la prospera città romana di Lugdunum in una sola notte. Scrivendo all'amico Lucilio, Seneca si chiese perché la sorte ci spezzi così facilmente: non perché i disastri siano rari, osservò, ma perché trattiamo ogni imprevisto come impossibile finché non ci colpisce."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Rehearsing Adversity Calmly",
                        it = "Simulare l'avversità a freddo"
                    ),
                    body = BilingualText(
                        en = "Premeditatio malorum—literally \"pre-meditation of evils\"—is the Stoic exercise of picturing plausible setbacks in advance while calm. By mentally walking through betrayal, delay, loss, or failure before stakes are live, you strip the event of shock value.",
                        it = "La premeditatio malorum—letteralmente \"premeditazione dei mali\"—è l'esercizio stoico di visualizzare in anticipo gli ostacoli plausibili quando si è lucidi. Attraversare mentalmente ritardi, perdite o fallimenti a mente fredda toglie all'evento la forza dello shock."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Not Chronic Anxiety",
                        it = "Non è ansia cronica"
                    ),
                    body = BilingualText(
                        en = "The discipline is bounded and analytical, the opposite of spiraling rumination. You spend five focused minutes asking \"What could break, and what is my first calm move?\", then return fully to the present—often with sharper gratitude for what has not broken.",
                        it = "È una pratica delimitata e analitica, l'opposto della ruminazione ansiosa. Dedichi cinque minuti mirati a chiederti \"Cosa può andare storto e qual è la mia prima mossa lucida?\", per poi tornare al presente—spesso con maggiore gratitudine per ciò che ancora funziona."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Modern Premortem",
                        it = "Il premortem moderno"
                    ),
                    body = BilingualText(
                        en = "Psychologist Gary Klein turned the same logic into the project \"premortem\": before launch, teams imagine the initiative has already failed a year from now and write its obituary. Working backward from imagined ruin uncovers blind spots that optimism hides.",
                        it = "Lo psicologo Gary Klein ha trasformato la stessa logica nel \"premortem\" progettuale: prima del lancio, il team immagina che l'iniziativa sia già fallita un anno dopo e ne scrive le cause. Risalire a ritroso dal fallimento simulato svela angoli ciechi che l'ottimismo nasconde."
                    )
                )
            ),
            connection = BilingualText(
                en = "In behavioral psychology, rehearsing concrete obstacle responses matches implementation intentions—pre-built if-then rules that anchor resilient habits under stress.",
                it = "In psicologia comportamentale, preparare risposte concrete agli ostacoli coincide con le intenzioni di implementazione: regole \"se-allora\" che sostengono abitudini solide sotto pressione."
            ),
            relatedLessonId = "psy_habits",
            quoteText = BilingualText(
                en = "The blow of an anticipated evil falls softly.",
                it = "Il colpo di un male previsto giunge più lieve."
            ),
            quoteAuthor = "Seneca",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the primary goal of Stoic premeditatio malorum?",
                        it = "Qual è lo scopo principale della premeditatio malorum stoica?"
                    ),
                    options = listOf(
                        BilingualText(en = "To convince yourself that every endeavor is doomed", it = "Convincersi che ogni impresa sia destinata al fallimento"),
                        BilingualText(en = "To remove the shock of foreseeable setbacks and prepare calm responses", it = "Eliminare lo shock degli imprevisti prevedibili e preparare risposte lucide"),
                        BilingualText(en = "To avoid taking any meaningful risks in life", it = "Evitare qualsiasi rischio significativo nella vita")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Seneca recommends rehearsing adversity so surprises lose their paralyzing force and contingency plans are ready.",
                        it = "Seneca consiglia di prefigurare le avversità affinché gli imprevisti perdano forza paralizzante e le contromisure siano già pronte."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How does premeditatio differ from anxious catastrophizing?",
                        it = "In cosa si differenzia la premeditatio dal catastrofismo ansioso?"
                    ),
                    options = listOf(
                        BilingualText(en = "It is time-boxed, calm, and paired with concrete coping steps", it = "È circoscritta nel tempo, lucida e abbinata a passi concreti di risposta"),
                        BilingualText(en = "It forbids imagining any loss of health or money", it = "Vieta di immaginare qualsiasi perdita di salute o denaro"),
                        BilingualText(en = "It relies on ignoring real probabilities", it = "Si basa sull'ignorare le probabilità reali")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Catastrophizing loops passively in fear, whereas premeditatio deliberately tests realistic risks and designs action.",
                        it = "Il catastrofismo gira a vuoto nella paura, mentre la premeditatio esamina rischi realistici e definisce l'azione."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In Gary Klein's premortem technique, what does a team assume before starting a project?",
                        it = "Nella tecnica del premortem di Gary Klein, cosa immagina un team prima di avviare un progetto?"
                    ),
                    options = listOf(
                        BilingualText(en = "That the budget has been doubled unexpectedly", it = "Che il budget sia stato raddoppiato all'improvviso"),
                        BilingualText(en = "That competitors have exited the market", it = "Che i concorrenti siano usciti dal mercato"),
                        BilingualText(en = "That the project has already failed in the future, and they must explain why", it = "Che il progetto sia già fallito in futuro e occorra spiegarne le ragioni")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Assuming future failure makes it socially safe for team members to voice doubts and spot preventable flaws early.",
                        it = "Dare per avvenuto il fallimento futuro rende psicologicamente sicuro esprimere dubbi e correggere falle evitabili in anticipo."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "phil_pragmatism",
            discipline = KnowledgeDiscipline.PHILOSOPHY,
            readMinutes = 4,
            title = BilingualText(
                en = "Pragmatism",
                it = "Pragmatismo"
            ),
            hook = BilingualText(
                en = "On a camping trip in the Adirondacks, William James found his friends shouting over a riddle: if a man circles a tree while a squirrel stays on the opposite side of the trunk, does the man go \"around\" the squirrel? James ended the brawl in ten seconds by asking what practical difference the word made.",
                it = "Durante un campeggio sugli Adirondack, William James trovò gli amici intenti a litigare su un indovinello: se un uomo gira attorno a un albero mentre uno scoiattolo resta sul lato opposto del tronco, l'uomo sta girando \"attorno\" allo scoiattolo? James chiuse la disputa in dieci secondi chiedendo quale differenza pratica facesse quella parola."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Pragmatic Maxim",
                        it = "La massima pragmatica"
                    ),
                    body = BilingualText(
                        en = "Born in 1870s Cambridge, Massachusetts through Charles Sanders Peirce, William James, and later John Dewey, pragmatism measures concepts by their conceivable practical effects. If two grand metaphysical theories produce identical experiences and predictions, the dispute is purely verbal.",
                        it = "Nato negli anni 1870 a Cambridge, nel Massachusetts, grazie a Charles Sanders Peirce, William James e poi John Dewey, il pragmatismo misura i concetti dai loro possibili effetti pratici. Se due teorie metafisiche producono esperienze e previsioni identiche, la disputa è puramente verbale."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Truth as Working Hypothesis",
                        it = "Verità come ipotesi verificata"
                    ),
                    body = BilingualText(
                        en = "Pragmatism does not mean \"anything convenient is true.\" Peirce insisted on fallibilism: beliefs are tools that earn credibility by surviving public experiment, prediction, and real-world friction—and remain open to revision when new evidence arrives.",
                        it = "Pragmatismo non significa \"è vero tutto ciò che fa comodo\". Peirce insistette sul fallibilismo: le credenze sono strumenti che guadagnano credito superando esperimenti pubblici, previsioni e attrito con la realtà, restando sempre rivedibili di fronte a nuove prove."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Maps, Not Mirrors",
                        it = "Mappe, non specchi"
                    ),
                    body = BilingualText(
                        en = "Instead of asking whether an idea perfectly mirrors reality in the abstract, a pragmatist asks whether it is a reliable map for the terrain ahead. A subway diagram distorts exact street geometry, yet it beats a satellite photo when you need to change lines.",
                        it = "Invece di chiedersi se un'idea rispecchi in astratto la realtà assoluta, il pragmatista verifica se sia una mappa affidabile per il terreno davanti a sé. Lo schema della metropolitana distorce la geometria reale delle strade, ma batte una foto satellitare quando devi cambiare linea."
                    )
                )
            ),
            connection = BilingualText(
                en = "Where the Socratic method tests a belief's internal consistency through dialogue, pragmatism tests its external cash value through action and consequence.",
                it = "Mentre il metodo socratico verifica la coerenza interna di una credenza nel dialogo, il pragmatismo ne misura il valore reale attraverso l'azione e le conseguenze."
            ),
            relatedLessonId = "phil_socratic",
            quoteText = BilingualText(
                en = "True ideas are those that we can assimilate, validate, corroborate and verify.",
                it = "Le idee vere sono quelle che possiamo assimilare, convalidare, corroborare e verificare."
            ),
            quoteAuthor = "William James",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How did William James resolve the \"man and squirrel\" dispute?",
                        it = "Come risolse William James la disputa dell'\"uomo e dello scoiattolo\"?"
                    ),
                    options = listOf(
                        BilingualText(en = "By consulting an encyclopedia of zoology", it = "Consultando un'enciclopedia di zoologia"),
                        BilingualText(en = "By voting with the majority of campers", it = "Mettendo la questione ai voti tra i campeggiatori"),
                        BilingualText(en = "By distinguishing the two practical meanings of \"going around\"", it = "Distinguendo i due significati pratici dell'espressione \"girare attorno\"")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Passing north-east-south-west of the squirrel gives one answer, while passing in front, beside, and behind it gives another—so the argument dissolved once definitions were tied to observable movement.",
                        it = "Passare a nord, est, sud e ovest dello scoiattolo dà una risposta, mentre passargli davanti, di fianco e dietro ne dà un'altra: legando le parole al movimento osservabile la lite svanisce."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What does Peirce's \"fallibilism\" add to philosophical pragmatism?",
                        it = "Cosa aggiunge il \"fallibilismo\" di Peirce al pragmatismo filosofico?"
                    ),
                    options = listOf(
                        BilingualText(en = "The claim that no belief can ever be tested", it = "La tesi che nessuna credenza possa mai essere verificata"),
                        BilingualText(en = "The recognition that even well-tested beliefs remain provisional and open to correction", it = "La consapevolezza che anche le credenze ben verificate restano provvisorie e correggibili"),
                        BilingualText(en = "The rule that personal wishful thinking determines truth", it = "La regola secondo cui il desiderio personale determina la verità")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Fallibilism pairs practical usefulness with scientific humility: beliefs stand only as long as evidence keeps corroborating them.",
                        it = "Il fallibilismo unisce utilità pratica e umiltà scientifica: le credenze reggono finché le prove continuano a corroborarle."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "According to the pragmatic maxim, when is a theoretical debate empty?",
                        it = "Secondo la massima pragmatica, quando un dibattito teorico è vuoto?"
                    ),
                    options = listOf(
                        BilingualText(en = "When both competing theories lead to identical practical consequences", it = "Quando entrambe le teorie rivali portano a conseguenze pratiche identiche"),
                        BilingualText(en = "Whenever the topic involves mathematics or physics", it = "Ogni volta che l'argomento riguarda matematica o fisica"),
                        BilingualText(en = "When the debate takes longer than an hour", it = "Quando il dibattito dura più di un'ora")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "If no conceivable observation or action changes regardless of which side is right, the distinction carries no pragmatic meaning.",
                        it = "Se nessuna osservazione o azione concepibile cambia a seconda di chi ha ragione, la distinzione non ha significato pragmatico."
                    )
                )
            )
        ),

        // =========================================================================
        // HISTORY (5)
        // =========================================================================
        KnowledgeLesson(
            id = "hist_printing",
            discipline = KnowledgeDiscipline.HISTORY,
            readMinutes = 4,
            title = BilingualText(
                en = "Printing Press",
                it = "Stampa a caratteri mobili"
            ),
            hook = BilingualText(
                en = "In October 1517, an obscure German monk circulated ninety-five Latin theses attacking the sale of indulgences. Within two weeks they had swept Germany in vernacular pamphlets; within a month they crossed Europe—powered by a machine invented in Mainz six decades earlier.",
                it = "Nell'ottobre del 1517 un oscuro monaco tedesco fece circolare novantacinque tesi in latino contro la vendita delle indulgenze. Nel giro di due settimane invasero la Germania in opuscoli in volgare; in un mese attraversarono l'Europa, spinte da una macchina inventata a Magonza sessant'anni prima."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "A System, Not One Gadget",
                        it = "Un sistema, non un singolo oggetto"
                    ),
                    body = BilingualText(
                        en = "Woodblock and ceramic movable type already existed in East Asia centuries earlier, with Korea's Jikji printed in metal type in 1377. Johannes Gutenberg's c. 1450 breakthrough in Mainz combined a hand mold for uniform lead-tin-antimony alloy letters, oil-based ink, and a converted screw press—tailored to an alphabet of just a few dozen glyphs.",
                        it = "La xilografia e i caratteri mobili in ceramica esistevano già da secoli in Asia orientale, e in Corea il Jikji fu stampato in metallo nel 1377. La svolta di Johannes Gutenberg a Magonza intorno al 1450 combinò uno stampo manuale per caratteri uniformi in lega di piombo-stagno-antimonio, inchiostro a base oleosa e un torchio a vite, resi dirompenti da un alfabeto di poche decine di segni."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Collapsing the Cost of Copies",
                        it = "Il crollo del costo della copia"
                    ),
                    body = BilingualText(
                        en = "By 1500, over two hundred European cities hosted presses that had produced an estimated fifteen to twenty million volumes. Book prices fell by roughly eighty percent, breaking the monastery and court monopoly on literacy and turning vernacular dialects into standardized national languages.",
                        it = "Entro il 1500 oltre duecento città europee ospitavano tipografie che avevano prodotto tra i quindici e i venti milioni di volumi. Il prezzo dei libri crollò di circa l'ottanta per cento, spezzando il monopolio monastico e di corte sul sapere e trasformando i volgari locali in lingue nazionali standardizzate."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Fixity Enables Science",
                        it = "La fissità rende possibile la scienza"
                    ),
                    body = BilingualText(
                        en = "Hand-copied manuscripts drifted with every scribe's error, corroding maps, tables, and anatomical diagrams over generations. Identical printed editions let Copernicus, Vesalius, and Galileo compare exact star charts and errata across borders, turning knowledge from preservation into cumulative correction.",
                        it = "I manoscritti copiati a mano si degradavano a ogni errore dell'amanuense, corrompendo mappe, tabelle e tavole anatomiche di generazione in generazione. Edizioni a stampa identiche permisero a Copernico, Vesalio e Galileo di confrontare dati esatti oltre i confini, trasformando il sapere da conservazione a correzione cumulativa."
                    )
                )
            ),
            connection = BilingualText(
                en = "Cheap print transformed ideas, standardized languages, and pamphlets into border-crossing tools of cultural influence—an early engine of geopolitical soft power.",
                it = "La stampa economica trasformò idee, lingue standardizzate e opuscoli in strumenti transfrontalieri di influenza culturale: un primo motore del soft power geopolitico."
            ),
            relatedLessonId = "geo_softpower",
            quoteText = BilingualText(
                en = "Printing, gunpowder, and the magnet have changed the whole face and state of things throughout the world.",
                it = "La stampa, la polvere da sparo e la bussola hanno cambiato l'intero volto e lo stato delle cose nel mondo."
            ),
            quoteAuthor = "Francis Bacon",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did Gutenberg's press scale so explosively in fifteenth-century Europe?",
                        it = "Perché la pressa di Gutenberg si diffuse così rapidamente nell'Europa del Quattrocento?"
                    ),
                    options = listOf(
                        BilingualText(en = "It combined repeatable metal-type casting, oil ink, and a press with a small alphabet", it = "Univa fusione seriale di caratteri metallici, inchiostro oleoso e torchio con un alfabeto ridotto"),
                        BilingualText(en = "It was the first time paper or ink had ever been used anywhere in the world", it = "Era la prima volta nella storia mondiale in cui si usavano carta o inchiostro"),
                        BilingualText(en = "European monarchs legally banned handwritten letters in 1455", it = "I sovrani europei vietarono per legge le lettere manoscritte nel 1455")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Movable type existed earlier in East Asia, but Gutenberg's integrated casting-and-press workflow paired with a compact Latin alphabet drove rapid mass production.",
                        it = "I caratteri mobili esistevano già in Asia orientale, ma il flusso integrato di fusione e stampa di Gutenberg abbinato al ridotto alfabeto latino rese velocissima la produzione di massa."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How did \"typographical fixity\" accelerate the Scientific Revolution?",
                        it = "In che modo la \"fissità tipografica\" accelerò la Rivoluzione scientifica?"
                    ),
                    options = listOf(
                        BilingualText(en = "It prevented scholars from ever revising older books", it = "Impediva agli studiosi di correggere mai i libri precedenti"),
                        BilingualText(en = "Scholars across Europe could inspect identical data tables and publish corrections", it = "Gli studiosi di tutta Europa potevano esaminare tabelle identiche e pubblicare correzioni"),
                        BilingualText(en = "It forced all scientists to write exclusively in ancient Greek", it = "Costringeva tutti gli scienziati a scrivere solo in greco antico")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Reliable identical copies stopped scribal drift and let distant researchers verify, critique, and improve shared observations.",
                        it = "Copie identiche e affidabili arrestarono gli errori di trascrizione e permisero a ricercatori lontani di verificare e migliorare le osservazioni comuni."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What linguistic side effect followed the surge in printed pamphlets and books?",
                        it = "Quale effetto linguistico accompagnò l'esplosione di libri e opuscoli a stampa?"
                    ),
                    options = listOf(
                        BilingualText(en = "Latin completely replaced every spoken European dialect", it = "Il latino sostituì completamente tutti i dialetti europei parlati"),
                        BilingualText(en = "Literacy declined outside monasteries", it = "L'alfabetizzazione diminuì fuori dai monasteri"),
                        BilingualText(en = "Vernacular languages standardized as printers targeted wider regional markets", it = "Le lingue volgari si standardizzarono mentre gli stampatori puntavano a mercati regionali più ampi")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Printers favored widely readable spellings and vernacular editions to sell more copies, consolidating modern national languages.",
                        it = "Per vendere più copie gli stampatori adottarono ortografie condivise ed edizioni in volgare, consolidando le moderne lingue nazionali."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "hist_silk_road",
            discipline = KnowledgeDiscipline.HISTORY,
            readMinutes = 5,
            title = BilingualText(
                en = "Silk Road Networks",
                it = "Vie della Seta"
            ),
            hook = BilingualText(
                en = "In first-century Rome, senators grumbled that translucent Chinese silk was draining the empire's silver eastwards—yet virtually no Roman merchant ever set foot in Chang'an, and no Han caravan ever saw the Tiber. Goods crossed six thousand kilometers like a relay baton passed between hundreds of oasis middlemen.",
                it = "Nella Roma del I secolo i senatori protestavano perché la seta cinese traslucida drenava verso oriente l'argento dell'impero, eppure quasi nessun mercante romano mise mai piede a Chang'an, né alcuna carovana Han vide mai il Tevere. Le merci percorrevano seimila chilometri come un testimone passato tra centinaia di intermediari delle oasi."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Web, Not Single Highway",
                        it = "Una rete, non una strada"
                    ),
                    body = BilingualText(
                        en = "Geographer Ferdinand von Richthofen coined the term Seidenstraße only in 1877. In reality, it was a shifting web of overland desert trails, mountain passes, and Indian Ocean sea lanes linking Chang'an, Samarkand, Baghdad, and Venice—with Sogdian, Persian, Arab, and Indian brokers anchoring the middle.",
                        it = "Il geografo Ferdinand von Richthofen coniò il termine Seidenstraße solo nel 1877. In realtà si trattava di una rete mutevole di piste carovaniere, passi montani e rotte marittime dell'Oceano Indiano tra Chang'an, Samarcanda, Baghdad e Venezia, sostenuta da mercanti sogdiani, persiani, arabi e indiani."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Cargo Beyond Luxury",
                        it = "Non solo merci di lusso"
                    ),
                    body = BilingualText(
                        en = "Silk, horses, glass, spices, and silver paid for the caravans, but the most transformative cargo weighed almost nothing. Papermaking, Hindu-Arabic numerals, gunpowder, algebra, Buddhism, and Islam traveled the exact same caravanserais—alongside Yersinia pestis, the plague bacterium that rode fourteenth-century trade routes into Europe.",
                        it = "Seta, cavalli, vetro, spezie e argento finanziavano le carovane, ma il carico più trasformativo non pesava quasi nulla. Carta, cifre indo-arabe, polvere da sparo, algebra, buddhismo e islam viaggiarono negli stessi caravanserragli—insieme a Yersinia pestis, il batterio della peste giunto in Europa nel Trecento."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Empires as Bandwidth",
                        it = "Gli imperi come infrastruttura"
                    ),
                    body = BilingualText(
                        en = "Long-distance trade surged whenever unified powers lowered protection costs across the steppe—first under the Han and Kushan empires, then during the Tang-Abbasid era, and peaking under the Pax Mongolica with its relay stations and passports (paiza). When imperial order fractured and oceanic navigation matured after 1500, gravity shifted decisively to the sea.",
                        it = "Il commercio a lunga distanza fioriva ogni volta che poteri stabili riducevano i costi di sicurezza nella steppa: prima con gli imperi Han e Kushan, poi tra Tang e Abbasidi, fino all'apice della Pax Mongolica con stazioni di posta e salvacondotti (paiza). Con la frammentazione imperiale e le rotte oceaniche dopo il 1500, il baricentro si spostò sul mare."
                    )
                )
            ),
            connection = BilingualText(
                en = "Centuries before modern economics formalized comparative advantage, Eurasian oasis cities grew wealthy by specializing in goods, craftsmanship, and brokerage where their local costs were lowest.",
                it = "Secoli prima che l'economia moderna formalizzasse il vantaggio comparato, le città-oasi eurasiatiche prosperarono specializzandosi nei beni, nelle manifatture e nell'intermediazione in cui avevano i costi relativi più bassi."
            ),
            relatedLessonId = "econ_comparative",
            quoteText = BilingualText(
                en = "There is no year in which India does not drain the Roman Empire of more than fifty million sesterces.",
                it = "Non passa anno senza che l'India dreni dall'Impero romano più di cinquanta milioni di sesterzi."
            ),
            quoteAuthor = "Pliny the Elder",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How did most goods actually travel from China to the Mediterranean along the Silk Roads?",
                        it = "Come viaggiavano concretamente la maggior parte delle merci dalla Cina al Mediterraneo lungo le Vie della Seta?"
                    ),
                    options = listOf(
                        BilingualText(en = "Single state-owned Roman convoys marching straight to Beijing", it = "Singoli convogli statali romani in marcia diretta fino a Pechino"),
                        BilingualText(en = "Through chains of regional merchants and oasis hubs acting as relays", it = "Attraverso catene di mercanti regionali e città-oasi che fungevano da staffetta"),
                        BilingualText(en = "Exclusively along a single paved stone road built by Alexander the Great", it = "Esclusivamente lungo un'unica strada lastricata costruita da Alessandro Magno")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Almost no merchant walked the entire transcontinental route; goods changed hands repeatedly across Central Asian, Persian, and maritime intermediaries.",
                        it = "Quasi nessun mercante percorreva l'intera tratta transcontinentale: le merci passavano più volte di mano tra intermediari centroasiatici, persiani e marittimi."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which unintended passenger spread along the fourteenth-century Eurasian trade network?",
                        it = "Quale passeggero indesiderato si diffuse lungo la rete commerciale eurasiatica del Trecento?"
                    ),
                    options = listOf(
                        BilingualText(en = "Potato blight from the Andes", it = "La peronospora della patata dalle Ande"),
                        BilingualText(en = "Industrial coal smog", it = "Lo smog industriale del carbone"),
                        BilingualText(en = "The Black Death (Yersinia pestis)", it = "La Peste Nera (Yersinia pestis)")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "The same high-velocity Pax Mongolica trade links that carried silk and silver also carried plague-bearing fleas across Eurasia and into Mediterranean ports.",
                        it = "Gli stessi collegamenti veloci della Pax Mongolica che trasportavano seta e argento diffusero le pulci portatrici della peste dall'Asia fino ai porti mediterranei."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did Pax Mongolica dramatically expand overland Eurasian trade?",
                        it = "Perché la Pax Mongolica espanse in modo drastico il commercio terrestre eurasiatico?"
                    ),
                    options = listOf(
                        BilingualText(en = "Unified rule reduced banditry, standardized tolls, and maintained relay posts", it = "Il dominio unificato ridusse il banditismo, uniformò i dazi e mantenne stazioni di posta"),
                        BilingualText(en = "The Mongols banned all maritime shipping across the Indian Ocean", it = "I Mongoli vietarono ogni navigazione marittima nell'Oceano Indiano"),
                        BilingualText(en = "They invented steam locomotives for steppe caravans", it = "Inventarono locomotive a vapore per le carovane della steppa")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Single-empire security, passport tablets (paiza), and postal stations slashed transaction and protection costs across the steppe.",
                        it = "Sicurezza unificata, salvacondotti (paiza) e stazioni di posta abbatterono i costi di protezione e di transazione attraverso la steppa."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "hist_bronze",
            discipline = KnowledgeDiscipline.HISTORY,
            readMinutes = 5,
            title = BilingualText(
                en = "Bronze Age Collapse",
                it = "Crollo dell'età del bronzo"
            ),
            hook = BilingualText(
                en = "Around 1185 BCE, the king of Ugarit dictated a desperate clay tablet pleading for troops as enemy ships burned his coastal towns. The letter was still baking in the kiln when invaders torched the palace—preserving an eyewitness snapshot of a globalized world unraveling in a single generation.",
                it = "Intorno al 1185 a.C. il re di Ugarit dettò una tavoletta d'argilla disperata chiedendo rinforzi mentre navi nemiche bruciavano le sue città costiere. La lettera era ancora nel forno di cottura quando gli assalitori incendiarono il palazzo, fissando l'istantanea di un mondo globalizzato che si sfaldava nell'arco di una generazione."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The First Globalized Club",
                        it = "Il primo club globalizzato"
                    ),
                    body = BilingualText(
                        en = "Before 1200 BCE, Mycenaean Greece, Hittite Anatolia, Egypt, Assyria, Babylonia, and Canaanite ports formed a tightly wired diplomatic and trade system. Bronze itself required alloying copper (abundant in Cyprus) with tin (hauled from Afghanistan or Cornwall), making every major army dependent on international supply chains.",
                        it = "Prima del 1200 a.C., Grecia micenea, Anatolia ittita, Egitto, Assiria, Babilonia e porti cananei formavano un sistema diplomatico e commerciale strettamente interconnesso. Lo stesso bronzo richiedeva di legare rame (abbondante a Cipro) con stagno (importato dall'Afghanistan o dalla Cornovaglia), rendendo ogni grande esercito dipendente da filiere internazionali."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "A Systems Collapse",
                        it = "Un collasso sistemico"
                    ),
                    body = BilingualText(
                        en = "Historian Eric Cline describes the catastrophe around 1177 BCE not as a single villain's victory, but as a cascading systems collapse. Prolonged megadroughts documented in pollen cores triggered famine; earthquakes hit key fault zones; internal rebellions erupted; and displaced maritime raiders—the \"Sea Peoples\"—struck states already weakened by broken trade.",
                        it = "Lo storico Eric Cline descrive la catastrofe intorno al 1177 a.C. non come l'opera di un solo nemico, ma come un collasso sistemico a cascata. Lunghe megasiccità documentate dai carotaggi pollinici scatenarono carestie, terremoti colpirono le faglie chiave, esplosero rivolte interne e predoni marittimi sfollati—i \"Popoli del Mare\"—colpirono Stati già prostrati dal blocco dei commerci."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Aftermath and Reinvention",
                        it = "Macerie e reinvenzione"
                    ),
                    body = BilingualText(
                        en = "Within fifty years, the Hittite Empire vanished, Mycenaean palaces fell silent, and Linear B writing disappeared from Greece for centuries. Yet scarcity forced adaptation: with tin routes severed, smiths turned to locally abundant iron, and nimble Levantine city-states like Phoenicia spread the alphabet across the Mediterranean.",
                        it = "In cinquant'anni l'Impero ittita scomparve, i palazzi micenei si spensero e la scrittura Lineare B sparì dalla Grecia per secoli. Ma la scarsità impose l'adattamento: interrotte le rotte dello stagno, i fabbri passarono al ferro reperibile localmente e agili città levantine come i Fenici diffusero l'alfabeto nel Mediterraneo."
                    )
                )
            ),
            connection = BilingualText(
                en = "Tightly coupled trade networks still share the Late Bronze Age's vulnerability: disrupting just a few maritime chokepoints can turn regional shocks into cascading global shortages.",
                it = "Le reti commerciali odierne condividono ancora la vulnerabilità del Tardo Bronzo: bloccare pochi colli di bottiglia marittimi può trasformare uno shock regionale in una carenza globale a cascata."
            ),
            relatedLessonId = "geo_chokepoints",
            quoteText = BilingualText(
                en = "No land could stand before their arms, from Hatti, Kode, Carchemish, Arzawa, and Alashiya on, being cut off at one time.",
                it = "Nessuna terra poté resistere alle loro armi: da Hatti, Kode, Karkemish, Arzawa e Alashiya in poi, furono recise tutte insieme."
            ),
            quoteAuthor = "Ramesses III (Medinet Habu inscription, c. 1177 BCE)",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did bronze production make Late Bronze Age empires structurally interdependent?",
                        it = "Perché la produzione del bronzo rendeva strutturalmente interdipendenti gli imperi del Tardo Bronzo?"
                    ),
                    options = listOf(
                        BilingualText(en = "Bronze could only be smelted inside Egyptian temples", it = "Il bronzo poteva essere fuso solo nei templi egizi"),
                        BilingualText(en = "Bronze was minted solely as imperial paper currency", it = "Il bronzo veniva emesso solo come moneta cartacea imperiale"),
                        BilingualText(en = "Copper and tin deposits rarely co-occurred, requiring long-distance trade", it = "I giacimenti di rame e stagno raramente coesistevano, imponendo scambi a lunga distanza")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Making bronze demanded reliable shipments linking copper hubs like Cyprus with distant tin sources such as Central Asia.",
                        it = "Produrre bronzo richiedeva forniture costanti che collegassero centri cupriferi come Cipro a fonti lontane di stagno come l'Asia centrale."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What do modern archaeologists generally identify as the cause of the Bronze Age Collapse?",
                        it = "Quale causa indicano oggi in genere gli archeologi per il Crollo dell'età del bronzo?"
                    ),
                    options = listOf(
                        BilingualText(en = "A compounding cascade of drought, trade disruption, internal unrest, and invasions", it = "Una cascata combinata di siccità, blocco dei commerci, rivolte interne e invasioni"),
                        BilingualText(en = "A single decisive naval battle won by Athens", it = "Una singola battaglia navale decisiva vinta da Atene"),
                        BilingualText(en = "A peaceful diplomatic treaty dissolving all palaces", it = "Un trattato diplomatico pacifico che sciolse tutti i palazzi")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Evidence points to multiple overlapping stresses hitting a brittle, tightly linked network simultaneously.",
                        it = "Le prove indicano più fattori di stress sovrapposti che colpirono insieme una rete fragile e strettamente interdipendente."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How did the collapse accelerate the transition to the Iron Age?",
                        it = "In che modo il collasso accelerò il passaggio all'Età del ferro?"
                    ),
                    options = listOf(
                        BilingualText(en = "Early iron was immediately far easier to cast than bronze", it = "Il ferro primitivo era subito molto più facile da fondere del bronzo"),
                        BilingualText(en = "Severed tin supply lines pushed smiths toward widely available local iron ore", it = "L'interruzione delle rotte dello stagno spinse i fabbri verso il minerale di ferro locale"),
                        BilingualText(en = "Iron meteorites fell simultaneously across every Mediterranean kingdom", it = "Meteoriti di ferro caddero contemporaneamente su tutti i regni mediterranei")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Iron required higher furnace temperatures, but its ore was locally abundant once international tin shipments dried up.",
                        it = "Il ferro richiedeva forni più caldi, ma il suo minerale era disponibile localmente una volta esaurite le importazioni di stagno."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "hist_renaissance",
            discipline = KnowledgeDiscipline.HISTORY,
            readMinutes = 4,
            title = BilingualText(
                en = "Renaissance Patronage",
                it = "Mecenatismo rinascimentale"
            ),
            hook = BilingualText(
                en = "Cosimo de' Medici held almost no permanent royal title in Florence, yet he spent a staggering fraction of Europe's largest banking fortune funding domes, libraries, and frescoes. Was it pure love of beauty—or the sharpest political and financial investment of the fifteenth century?",
                it = "Cosimo de' Medici non deteneva quasi alcun titolo sovrano permanente a Firenze, eppure spese una quota enorme della più grande fortuna bancaria d'Europa per finanziare cupole, biblioteche e affreschi. Era puro amore per la bellezza o l'investimento politico e finanziario più lucido del Quattrocento?"
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Magnificence as Legitimacy",
                        it = "Magnificenza come legittimità"
                    ),
                    body = BilingualText(
                        en = "Italian city-states were fierce arenas of rival families, guilds, and popes with fragile legal claims to power. Commissioning public architecture and chapel cycles—what humanists called magnificentia—converted private banking profits into visible civic authority and spiritual insurance against the sin of usury.",
                        it = "Le città-Stato italiane erano arene feroci di famiglie rivali, corporazioni e papi con titoli di potere fragili. Commissionare architetture pubbliche e cicli di affreschi—ciò che gli umanisti chiamavano magnificentia—convertiva i profitti bancari in autorità civica visibile e in riscatto spirituale dal peccato d'usura."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Competition Bred Innovation",
                        it = "La competizione creò innovazione"
                    ),
                    body = BilingualText(
                        en = "Unlike centralized empires with one court style, fractured Renaissance Italy pitted Florence, Venice, Milan, Urbino, and Rome against one another. Artists like Brunelleschi, Leonardo, and Michelangelo could play patrons off each other, turning workshop competition into breakthroughs in linear perspective, engineering, and anatomy.",
                        it = "A differenza degli imperi centralizzati con un solo stile di corte, l'Italia frammentata metteva in gara Firenze, Venezia, Milano, Urbino e Roma. Artisti come Brunelleschi, Leonardo e Michelangelo potevano far competere i committenti, trasformando la rivalità tra botteghe in svolte di prospettiva, ingegneria e anatomia."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Who Paid, Shaped What Survived",
                        it = "Chi pagava decideva il messaggio"
                    ),
                    body = BilingualText(
                        en = "Patronage contracts were brutally specific: buyers often dictated the exact weight of ultramarine pigment, which family members appeared as saints or Magi, and how prominently their coat of arms sat. Even masterpieces were negotiated bargains between artistic ambition and a sponsor's strategic message.",
                        it = "I contratti di committenza erano estremamente precisi: gli acquirenti stabilivano spesso la quantità esatta di blu oltremare, quali familiari dovessero comparire come santi o Magi e dove collocare lo stemma. Persino i capolavori nascevano dal negoziato tra ambizione artistica e messaggio strategico del mecenate."
                    )
                )
            ),
            connection = BilingualText(
                en = "In markets plagued by asymmetric information, lavish public patronage served as a costly signal: only a deeply solvent banker or stable ruler could afford marble chapels and masterworks.",
                it = "In mercati segnati dall'asimmetria informativa, il mecenatismo pubblico fungeva da segnale costoso: solo un banchiere davvero solvibile o un signore solido poteva permettersi cappelle in marmo e capolavori."
            ),
            relatedLessonId = "econ_asymmetry",
            quoteText = BilingualText(
                en = "I know the humors of this city: fifty years will not pass before we are driven out, but the buildings will remain.",
                it = "Conosco gli umori di questa città: non passeranno cinquant'anni che saremo cacciati, ma gli edifici resteranno."
            ),
            quoteAuthor = "Cosimo de' Medici",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did Renaissance banking families invest heavily in public churches and palaces?",
                        it = "Perché le famiglie bancarie rinascimentali investivano ingenti somme in chiese e palazzi pubblici?"
                    ),
                    options = listOf(
                        BilingualText(en = "It built civic legitimacy, signaled financial strength, and countered accusations of usury", it = "Costruiva legittimità civica, segnalava solidità finanziaria e controbilanciava l'accusa di usura"),
                        BilingualText(en = "Guild law forced bankers to spend all profits on paintings every year", it = "Le leggi delle arti obbligavano i banchieri a spendere ogni anno tutti gli utili in dipinti"),
                        BilingualText(en = "Artists worked entirely for free in exchange for citizenship", it = "Gli artisti lavoravano gratis in cambio della cittadinanza")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Public magnificence blended politics, reputation, and piety into durable symbols of status.",
                        it = "La magnificenza pubblica fondeva politica, reputazione e devozione in simboli durevoli di prestigio."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How did Italy's political fragmentation affect Renaissance artistic innovation?",
                        it = "Come influì la frammentazione politica italiana sull'innovazione artistica del Rinascimento?"
                    ),
                    options = listOf(
                        BilingualText(en = "It froze art into one rigid style enforced across the peninsula", it = "Congelò l'arte in un unico stile rigido imposto in tutta la penisola"),
                        BilingualText(en = "It prevented architects from traveling between cities", it = "Impedì agli architetti di spostarsi da una città all'altra"),
                        BilingualText(en = "Rivalry among cities and courts created intense demand for standout talent", it = "La rivalità tra città e corti generò una forte domanda di talenti capaci di distinguersi")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Competing patrons bid for top workshops, giving skilled artists leverage and funding ambitious technical experiments.",
                        it = "Committenti rivali si contendevano le botteghe migliori, offrendo agli artisti forza contrattuale e risorse per esperimenti tecnici audaci."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What do surviving Renaissance art contracts reveal about the artist-patron relationship?",
                        it = "Cosa rivelano i contratti artistici rinascimentali sul rapporto tra artista e committente?"
                    ),
                    options = listOf(
                        BilingualText(en = "Patrons never intervened in subject matter or materials", it = "I committenti non intervenivano mai su soggetti o materiali"),
                        BilingualText(en = "Patrons frequently specified expensive pigments, subjects, and family emblems", it = "I committenti specificavano spesso pigmenti pregiati, soggetti ed emblemi familiari"),
                        BilingualText(en = "Works were sold anonymously through stock exchanges", it = "Le opere venivano vendute in forma anonima attraverso borse valori")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Contracts often itemized lapis lazuli blue, gold leaf, deadlines, and iconography—showing art was a strategic collaboration.",
                        it = "I contratti elencavano spesso blu lapislazzuli, foglia d'oro, scadenze e iconografia, mostrando una collaborazione strategica."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "hist_bretton",
            discipline = KnowledgeDiscipline.HISTORY,
            readMinutes = 5,
            title = BilingualText(
                en = "Bretton Woods",
                it = "Accordi di Bretton Woods"
            ),
            hook = BilingualText(
                en = "In July 1944, while Allied troops were still fighting in Normandy, 730 delegates from forty-four nations checked into a New Hampshire mountain hotel with an audacious brief: design a brand-new world monetary system from scratch before the guns even fell silent.",
                it = "Nel luglio del 1944, mentre le truppe alleate combattevano ancora in Normandia, 730 delegati di quarantaquattro nazioni si riunirono in un albergo montano del New Hampshire con un mandato audace: progettare da zero un nuovo sistema monetario mondiale prima ancora che tacessero i cannoni."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Ending Beggar-Thy-Neighbor Chaos",
                        it = "Fine delle svalutazioni competitive"
                    ),
                    body = BilingualText(
                        en = "The delegates were haunted by the 1930s, when countries slashed currency values and erected tariff walls to export unemployment—deepening the Great Depression and fueling authoritarianism. Bretton Woods locked currencies to the US dollar at adjustable pegs, while the United States pledged to redeem foreign central banks' dollars for gold at 35 dollars an ounce.",
                        it = "I delegati erano segnati dagli anni Trenta, quando i paesi svalutavano le monete e alzavano dazi per esportare disoccupazione, aggravando la Grande Depressione e alimentando i totalitarismi. Bretton Woods ancorò le valute al dollaro a cambi fissi aggiustabili, mentre gli Stati Uniti si impegnarono a convertire i dollari delle banche centrali estere in oro a 35 dollari l'oncia."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Keynes vs. White",
                        it = "Keynes contro White"
                    ),
                    body = BilingualText(
                        en = "Britain's John Maynard Keynes proposed a neutral supranational settlement currency—the \"bancor\"—that would penalize both chronic debtors and chronic trade surplus nations. America's Harry Dexter White held the world's largest gold hoard and won the decisive architecture instead: a dollar-centered system backed by two new institutions, the IMF and the World Bank.",
                        it = "Il britannico John Maynard Keynes propose una moneta sovranazionale neutrale—il \"bancor\"—che penalizzasse sia i debitori cronici sia i paesi in surplus permanente. L'americano Harry Dexter White disponeva della più grande riserva aurea al mondo e impose la sua architettura: un sistema centrato sul dollaro, affiancato da Fondo Monetario Internazionale e Banca Mondiale."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Triffin Dilemma & 1971",
                        it = "Il dilemma di Triffin e il 1971"
                    ),
                    body = BilingualText(
                        en = "Economist Robert Triffin spotted a fatal contradiction: to supply the growing global economy with enough dollars, the US had to run persistent deficits—eventually putting far more dollars abroad than gold in Fort Knox. When foreign governments demanded gold anyway, President Nixon closed the gold window in August 1971, inaugurating today's floating fiat era.",
                        it = "L'economista Robert Triffin individuò una contraddizione fatale: per fornire abbastanza dollari all'economia globale in crescita, gli Stati Uniti dovevano accumulare deficit persistenti, facendo circolare all'estero molti più dollari dell'oro custodito a Fort Knox. Quando i governi esteri chiesero comunque oro, nell'agosto 1971 il presidente Nixon sospese la convertibilità, aprendo l'era moderna delle valute fiat a cambio fluttuante."
                    )
                )
            ),
            connection = BilingualText(
                en = "Once the 1971 Nixon Shock severed currencies from gold, restraining inflation and safeguarding purchasing power came to depend entirely on central bank discipline and public credibility.",
                it = "Una volta che lo shock di Nixon del 1971 recise il legame con l'oro, contenere l'inflazione e tutelare il potere d'acquisto finì per dipendere interamente dalla disciplina e dalla credibilità delle banche centrali."
            ),
            relatedLessonId = "econ_inflation",
            quoteText = BilingualText(
                en = "If we can continue in a larger task as we have begun in this limited task, there is hope for the world.",
                it = "Se sapremo proseguire in un compito più grande come abbiamo iniziato in questo compito limitato, c'è speranza per il mondo."
            ),
            quoteAuthor = "John Maynard Keynes",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How did the original Bretton Woods monetary peg work?",
                        it = "Come funzionava l'ancoraggio monetario originario di Bretton Woods?"
                    ),
                    options = listOf(
                        BilingualText(en = "Every citizen could trade paper bills for silver at local post offices", it = "Ogni cittadino poteva cambiare banconote in argento negli uffici postali"),
                        BilingualText(en = "Member currencies pegged to the US dollar, which was convertible to gold at 35 dollars an ounce", it = "Le valute aderenti erano legate al dollaro USA, convertibile in oro a 35 dollari l'oncia"),
                        BilingualText(en = "All forty-four nations immediately adopted Keynes's bancor currency", it = "Tutte le quarantaquattro nazioni adottarono subito il bancor di Keynes")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Bretton Woods created a gold-exchange standard anchored on US dollar convertibility for foreign official holders.",
                        it = "Bretton Woods creò un gold-exchange standard ancorato alla convertibilità del dollaro USA per le banche centrali estere."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What structural flaw did the Triffin Dilemma expose in the Bretton Woods system?",
                        it = "Quale difetto strutturale mise in luce il dilemma di Triffin nel sistema di Bretton Woods?"
                    ),
                    options = listOf(
                        BilingualText(en = "Supplying global dollar liquidity eventually undermined confidence in gold backing", it = "Fornire liquidità globale in dollari finiva per minare la credibilità della copertura aurea"),
                        BilingualText(en = "Gold mines produced too much metal, making gold worthless overnight", it = "Le miniere d'oro produssero troppo metallo, azzerandone il valore"),
                        BilingualText(en = "The IMF refused to allow international trade after 1960", it = "Il FMI vietò il commercio internazionale dopo il 1960")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "World trade needed expanding dollar reserves, yet expanding US liabilities abroad outstripped America's fixed gold stock.",
                        it = "Il commercio mondiale richiedeva riserve crescenti in dollari, ma i dollari in circolazione all'estero superarono le riserve auree statunitensi."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What immediate historical shift followed President Nixon's August 1971 decision?",
                        it = "Quale svolta storica immediata seguì alla decisione del presidente Nixon nell'agosto 1971?"
                    ),
                    options = listOf(
                        BilingualText(en = "The World Bank and IMF were permanently disbanded", it = "Banca Mondiale e FMI vennero sciolti in modo definitivo"),
                        BilingualText(en = "Europe returned to silver coins for international trade", it = "L'Europa tornò alle monete d'argento per il commercio internazionale"),
                        BilingualText(en = "Major currencies transitioned into floating fiat money unpegged from gold", it = "Le principali valute passarono al regime di moneta fiat a cambi fluttuanti svincolata dall'oro")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Ending dollar-gold convertibility dismantled the fixed-rate peg, though the IMF and World Bank adapted and remain central today.",
                        it = "La fine della convertibilità dollaro-oro smantellò i cambi fissi, mentre FMI e Banca Mondiale si adattarono restando centrali fino a oggi."
                    )
                )
            )
        ),

        // =========================================================================
        // SCIENCE (5)
        // =========================================================================
        KnowledgeLesson(
            id = "sci_entropy",
            discipline = KnowledgeDiscipline.SCIENCE,
            readMinutes = 4,
            title = BilingualText(
                en = "Entropy & Order",
                it = "Entropia e ordine"
            ),
            hook = BilingualText(
                en = "Stir a spoonful of milk into hot espresso and the swirl turns uniform brown in seconds; stir the spoon backward for a thousand years and the milk never unmixes. Why does the universe enforce a one-way street when every microscopic law of physics works equally well in reverse?",
                it = "Mescola un cucchiaino di latte nel caffè caldo e in pochi secondi la tazza diventa di un marrone uniforme; gira il cucchiaino al contrario per mille anni e il latte non si separerà mai più. Perché l'universo impone un senso unico quando le leggi microscopiche della fisica funzionano identicamente all'indietro?"
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Counting Microstates, Not Messiness",
                        it = "Contare i microstati, non il disordine"
                    ),
                    body = BilingualText(
                        en = "Popular metaphors call entropy \"disorder,\" but physicist Ludwig Boltzmann gave it a sharper meaning: entropy counts how many microscopic molecular arrangements look identical at the macroscopic scale. There are astronomically more ways for milk and coffee molecules to be interspersed than neatly separated, so random motion overwhelms separation by sheer probability.",
                        it = "Le metafore comuni definiscono l'entropia \"disordine\", ma il fisico Ludwig Boltzmann ne diede una definizione più precisa: l'entropia misura quante configurazioni microscopiche delle molecole producono lo stesso aspetto macroscopico. Esistono immensamente più modi per mescolare latte e caffè che per tenerli separati, quindi il moto casuale fa prevalere la miscela per pura probabilità."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Second Law's Arrow",
                        it = "La freccia del secondo principio"
                    ),
                    body = BilingualText(
                        en = "The Second Law of Thermodynamics states that total entropy in an isolated system never decreases over time. Heat flows spontaneously from hot to cold, batteries discharge, and friction turns organized motion into diffuse warmth—giving physics its unmistakable arrow of time.",
                        it = "Il secondo principio della termodinamica stabilisce che l'entropia totale di un sistema isolato non diminuisce mai nel tempo. Il calore fluisce spontaneamente dal caldo al freddo, le batterie si scaricano e l'attrito trasforma il moto ordinato in calore diffuso, dando alla fisica la sua inconfondibile freccia del tempo."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Life as Local Order",
                        it = "La vita come ordine locale"
                    ),
                    body = BilingualText(
                        en = "Cells, cities, and refrigerators do not violate the Second Law because they are open systems, not isolated boxes. As Erwin Schrödinger observed, living organisms maintain crisp internal order only by importing concentrated free energy—chiefly sunlight—and exporting even greater entropy as waste heat.",
                        it = "Cellule, città e frigoriferi non violano il secondo principio perché sono sistemi aperti, non scatole isolate. Come osservò Erwin Schrödinger, gli organismi viventi mantengono il proprio ordine interno solo importando energia libera concentrata—soprattutto luce solare—ed esportando un'entropia ancora maggiore sotto forma di calore di scarto."
                    )
                )
            ),
            connection = BilingualText(
                en = "Geopolitics rests on the same thermodynamic budget: modern economies sustain complex low-entropy infrastructure only by securing continuous flows of concentrated global energy.",
                it = "Anche la geopolitica risponde allo stesso bilancio termodinamico: le economie moderne reggono infrastrutture complesse a bassa entropia solo garantendosi flussi continui di energia concentrata."
            ),
            relatedLessonId = "geo_energy",
            quoteText = BilingualText(
                en = "The energy of the universe is constant. The entropy of the universe tends to a maximum.",
                it = "L'energia dell'universo è costante. L'entropia dell'universo tende a un massimo."
            ),
            quoteAuthor = "Rudolf Clausius",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In Ludwig Boltzmann's statistical mechanics, what does high entropy fundamentally mean?",
                        it = "Nella meccanica statistica di Ludwig Boltzmann, cosa significa fondamentalmente un'entropia elevata?"
                    ),
                    options = listOf(
                        BilingualText(en = "Energy has been permanently destroyed", it = "L'energia è stata distrutta in modo definitivo"),
                        BilingualText(en = "Molecules have stopped moving altogether", it = "Le molecole hanno smesso del tutto di muoversi"),
                        BilingualText(en = "Far more microscopic arrangements correspond to that macroscopic state", it = "Un numero immensamente maggiore di configurazioni microscopiche corrisponde a quello stato macroscopico")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "High-entropy states dominate because they can be realized by vastly more molecular microstates than low-entropy states.",
                        it = "Gli stati ad alta entropia prevalgono perché possono essere realizzati da moltissimi più microstati molecolari rispetto a quelli a bassa entropia."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do living organisms not violate the Second Law of Thermodynamics?",
                        it = "Perché gli organismi viventi non violano il secondo principio della termodinamica?"
                    ),
                    options = listOf(
                        BilingualText(en = "Biological chemistry is exempt from physical laws", it = "La chimica biologica è esente dalle leggi fisiche"),
                        BilingualText(en = "They are open systems that lower internal entropy while increasing net environmental entropy", it = "Sono sistemi aperti che riducono l'entropia interna aumentando però l'entropia netta dell'ambiente"),
                        BilingualText(en = "They operate at absolute zero temperature", it = "Operano alla temperatura dello zero assoluto")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Metabolism consumes low-entropy energy and radiates waste heat, so total entropy of organism plus surroundings still rises.",
                        it = "Il metabolismo consuma energia a bassa entropia ed emette calore disperso, quindi l'entropia totale di organismo e ambiente continua a crescere."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What happens to the total room temperature if you leave a refrigerator door open inside a sealed kitchen?",
                        it = "Cosa succede alla temperatura complessiva di una cucina sigillata se lasci aperto lo sportello del frigorifero?"
                    ),
                    options = listOf(
                        BilingualText(en = "The room warms up because the compressor adds electrical waste heat", it = "La stanza si scalda perché il compressore aggiunge calore di scarto elettrico"),
                        BilingualText(en = "The room cools down steadily until it freezes", it = "La stanza si raffredda progressivamente fino a congelare"),
                        BilingualText(en = "The temperature stays mathematically unchanged", it = "La temperatura resta matematicamente invariata")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "A refrigerator only pumps heat from inside to its rear coils while burning electricity, adding net heat to the sealed room.",
                        it = "Il frigorifero sposta calore dall'interno alla serpentina posteriore consumando elettricità, aggiungendo così calore netto alla stanza."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "sci_neuroplasticity",
            discipline = KnowledgeDiscipline.SCIENCE,
            readMinutes = 4,
            title = BilingualText(
                en = "Neuroplasticity",
                it = "Neuroplasticità"
            ),
            hook = BilingualText(
                en = "To earn a London black-cab license, candidates spend years memorizing 25,000 streets and 20,000 landmarks—\"The Knowledge.\" When neuroscientist Eleanor Maguire scanned their brains with MRI, she discovered their posterior hippocampi had physically grown measurably larger than those of matched non-drivers.",
                it = "Per ottenere la licenza dei taxi neri di Londra, i candidati studiano per anni 25.000 strade e 20.000 punti di riferimento: \"The Knowledge\". Quando la neuroscienziata Eleanor Maguire ne esaminò i cervelli con la risonanza magnetica, scoprì che il loro ippocampo posteriore era fisicamente cresciuto rispetto a quello di coetanei non tassisti."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Adult Brain Rewires",
                        it = "Il cervello adulto si ricabla"
                    ),
                    body = BilingualText(
                        en = "For much of the twentieth century, textbooks taught that brain anatomy hardened permanently after childhood. Imaging and cellular studies overturned that dogma: throughout adulthood, experience continuously strengthens, prunes, and reroutes synaptic connections in response to sustained demand.",
                        it = "Per gran parte del Novecento i manuali sostenevano che l'anatomia cerebrale si fissasse in modo definitivo dopo l'infanzia. Neuroimmagini e studi cellulari hanno rovesciato quel dogma: per tutta l'età adulta l'esperienza rafforza, pota e reindirizza le connessioni sinaptiche in risposta agli stimoli ripetuti."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Hebbian Wiring & Myelin",
                        it = "Sinapsi hebbiane e mielina"
                    ),
                    body = BilingualText(
                        en = "Psychologist Donald Hebb's rule—summarized as \"neurons that fire together, wire together\"—describes long-term potentiation: repeatedly co-activated synapses transmit signals more efficiently. Alongside synaptic remodeling, glial cells wrap frequently used axons in thicker myelin insulation, speeding signal conduction like upgrading dirt roads to fiber optics.",
                        it = "La regola di Donald Hebb—riassunta come \"i neuroni che si attivano insieme si legano insieme\"—descrive il potenziamento a lungo termine: le sinapsi co-attivate ripetutamente trasmettono in modo più efficiente. In parallelo, le cellule gliali avvolgono gli assoni più usati con guaine di mielina più spesse, velocizzando il segnale come passare da uno sterrato alla fibra ottica."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Plasticity Requires Friction",
                        it = "La plasticità chiede attrito"
                    ),
                    body = BilingualText(
                        en = "Passive scrolling barely triggers adult cortical reorganization because the brain conserves metabolic energy whenever autopilot suffices. Durable rewiring demands focused attention, error-driven feedback (which releases neuromodulators like acetylcholine and norepinephrine), and deep sleep—when the brain consolidates newly tagged circuits.",
                        it = "Lo scorrimento passivo attiva pochissimo la riorganizzazione corticale adulta, perché il cervello risparmia energia quando basta il pilota automatico. Un ricablaggio duraturo richiede attenzione focalizzata, feedback sugli errori (che rilascia neuromodulatori come acetilcolina e noradrenalina) e sonno profondo, fase in cui i nuovi circuiti si consolidano."
                    )
                )
            ),
            connection = BilingualText(
                en = "Because repeated neural pathways become faster and metabolically cheaper to fire, neuroplasticity provides the physical wiring underneath behavioral habits—helpful and unhelpful alike.",
                it = "Poiché i percorsi neurali ripetuti diventano più rapidi ed economicamente convenienti da attivare, la neuroplasticità costituisce l'infrastruttura fisica alla base delle abitudini, utili o dannose che siano."
            ),
            relatedLessonId = "psy_habits",
            quoteText = BilingualText(
                en = "Every man can, if he so desires, become the sculptor of his own brain.",
                it = "Ogni uomo può essere, se se lo propone, lo scultore del proprio cervello."
            ),
            quoteAuthor = "Santiago Ramón y Cajal",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What structural brain change did Eleanor Maguire observe in licensed London taxi drivers?",
                        it = "Quale cambiamento strutturale osservò Eleanor Maguire nei tassisti londinesi con licenza?"
                    ),
                    options = listOf(
                        BilingualText(en = "Enlarged posterior hippocampi linked to spatial navigation training", it = "Un ippocampo posteriore più sviluppato, legato all'addestramento alla navigazione spaziale"),
                        BilingualText(en = "A doubling of total skull volume during training", it = "Un raddoppio del volume cranico complessivo durante l'addestramento"),
                        BilingualText(en = "Complete loss of visual cortex activity while driving", it = "La scomparsa totale dell'attività nella corteccia visiva durante la guida")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Longitudinal scans confirmed that candidates who passed \"The Knowledge\" gained gray matter in the posterior hippocampus.",
                        it = "Le scansioni longitudinali confermarono che i candidati che superavano \"The Knowledge\" aumentavano la materia grigia nell'ippocampo posteriore."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How does myelination support skill mastery?",
                        it = "In che modo la mielinizzazione sostiene la padronanza di un'abilità?"
                    ),
                    options = listOf(
                        BilingualText(en = "It erases memories of previous skills to save room", it = "Cancella i ricordi delle abilità precedenti per fare spazio"),
                        BilingualText(en = "It insulates heavily used axons, speeding and timing electrical impulses", it = "Isola gli assoni più usati, rendendo gli impulsi elettrici più rapidi e precisi"),
                        BilingualText(en = "It replaces neurons with muscle fibers", it = "Sostituisce i neuroni con fibre muscolari")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Thicker myelin sheaths accelerate action potential propagation along practiced neural circuits.",
                        it = "Guaine mieliniche più spesse accelerano la propagazione del potenziale d'azione lungo i circuiti esercitati."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which combination most reliably drives adult neuroplastic change?",
                        it = "Quale combinazione guida in modo più affidabile il cambiamento neuroplastico nell'adulto?"
                    ),
                    options = listOf(
                        BilingualText(en = "Background audio played while multitasking passively", it = "Audio di sottofondo ascoltato mentre si fa multitasking passivo"),
                        BilingualText(en = "Sleep deprivation paired with effortless repetition", it = "Privazione di sonno abbinata a ripetizioni senza sforzo"),
                        BilingualText(en = "Focused attention, error-correcting practice, and restorative sleep", it = "Attenzione focalizzata, pratica con correzione degli errori e sonno ristoratore")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Alert engagement and error signals tag circuits for modification, while sleep consolidates those synaptic changes.",
                        it = "Impegno vigile e segnali di errore marcano i circuiti da modificare, mentre il sonno consolida i cambiamenti sinaptici."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "sci_circadian",
            discipline = KnowledgeDiscipline.SCIENCE,
            readMinutes = 4,
            title = BilingualText(
                en = "Circadian Rhythms",
                it = "Ritmi circadiani"
            ),
            hook = BilingualText(
                en = "In 1729, French astronomer Jean-Jacques d'Ortous de Mairan locked a mimosa plant inside a pitch-black cupboard—expecting its leaves to stay closed forever. Instead, they kept opening at dawn and folding at dusk in total darkness, revealing that life carries an internal clock.",
                it = "Nel 1729 l'astronomo francese Jean-Jacques d'Ortous de Mairan chiuse una pianta di mimosa in un armadio completamente buio, aspettandosi che le foglie restassero serrate per sempre. Invece continuarono ad aprirsi all'alba e a richiudersi al tramonto nel buio totale, svelando che la vita ospita un orologio interno."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Molecular Gearwork",
                        it = "L'ingranaggio molecolare"
                    ),
                    body = BilingualText(
                        en = "Nearly every cell in the human body runs a roughly 24-hour genetic feedback loop—discovered by 2017 Nobel laureates Jeffrey Hall, Michael Rosbash, and Michael Young—in which clock proteins build up, switch off their own genes, and degrade in a steady cycle. Coordinating this orchestra is a pinhead-sized master pacemaker in the hypothalamus: the suprachiasmatic nucleus (SCN).",
                        it = "Quasi ogni cellula umana segue un ciclo genetico di circa 24 ore—scoperto dai premi Nobel 2017 Jeffrey Hall, Michael Rosbash e Michael Young—in cui specifiche proteine si accumulano, spengono i propri geni e si degradano a ritmo regolare. A dirigere l'orchestra è un pacemaker grande quanto una capocchia di spillo nell'ipotalamo: il nucleo soprachiasmatico (SCN)."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Light Sets the Master Dial",
                        it = "La luce regola l'orologio"
                    ),
                    body = BilingualText(
                        en = "Because the endogenous human clock runs slightly longer than 24 hours on average, it must be reset daily by environmental cues called zeitgebers (\"time-givers\"). Specialized blue-sensitive retinal ganglion cells (ipRGCs) detect bright morning daylight and synchronize the SCN—while bright screens at midnight send a counterfeit sunrise signal that delays melatonin.",
                        it = "Poiché l'orologio interno umano dura in media poco più di 24 ore, va risincronizzato ogni giorno tramite segnali ambientali detti zeitgeber (\"datori di tempo\"). Cellule ganglionari retiniche sensibili alla luce blu (ipRGC) rilevano la luce del mattino e regolano l'SCN, mentre gli schermi luminosi a mezzanotte inviano una falsa alba che ritarda la melatonina."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "More Than Just Sleep",
                        it = "Ben oltre il sonno"
                    ),
                    body = BilingualText(
                        en = "Circadian phase governs core body temperature, morning cortisol rise, insulin sensitivity, reaction speed, and immune activity—meaning the same meal or same cognitive task hits different physiology at 9 AM versus 11 PM. Chronic misalignment, known as social jetlag or shift-work disruption, carries measurable metabolic and cognitive costs.",
                        it = "La fase circadiana regola temperatura corporea, picco mattutino di cortisolo, sensibilità all'insulina, tempi di reazione e difese immunitarie: lo stesso pasto o lo stesso compito mentale incontrano una fisiologia diversa alle 9 rispetto alle 23. Il disallineamento cronico, come il jetlag sociale o il lavoro a turni, comporta costi metabolici e cognitivi misurabili."
                    )
                )
            ),
            connection = BilingualText(
                en = "Because alertness and executive control crest and dip predictably across the day, aligning demanding work with your circadian peak makes entering psychological flow far less effortful.",
                it = "Poiché vigilanza e controllo esecutivo salgono e scendono in modo prevedibile nell'arco della giornata, allineare il lavoro più impegnativo al proprio picco circadiano rende molto più accessibile lo stato di flow."
            ),
            relatedLessonId = "psy_flow",
            quoteText = BilingualText(
                en = "The sensitive plant senses the Sun without seeing it in any way.",
                it = "La sensitiva sente il Sole senza vederlo in alcun modo."
            ),
            quoteAuthor = "Académie Royale des Sciences (1729, on de Mairan's experiment)",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What did de Mairan's 1729 dark-cupboard plant experiment demonstrate?",
                        it = "Cosa dimostrò l'esperimento di de Mairan del 1729 sulla pianta al buio?"
                    ),
                    options = listOf(
                        BilingualText(en = "Plants stop all biological rhythms as soon as sunlight disappears", it = "Le piante interrompono ogni ritmo biologico appena scompare la luce solare"),
                        BilingualText(en = "Daily leaf movements are driven by an endogenous internal clock, not sunlight alone", it = "I movimenti giornalieri delle foglie dipendono da un orologio interno endogeno, non solo dalla luce"),
                        BilingualText(en = "Mimosa plants can photosynthesize in total darkness", it = "Le piante di mimosa possono fare fotosintesi al buio totale")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Continuing to open and fold in constant darkness proved the rhythm originated inside the organism rather than passively reacting to light.",
                        it = "Continuare ad aprirsi e chiudersi nel buio costante dimostrò che il ritmo nasceva dentro l'organismo invece di essere una semplice risposta passiva alla luce."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the primary role of the suprachiasmatic nucleus (SCN) in mammals?",
                        it = "Qual è il ruolo principale del nucleo soprachiasmatico (SCN) nei mammiferi?"
                    ),
                    options = listOf(
                        BilingualText(en = "Storing long-term episodic memories", it = "Archiviare i ricordi episodici a lungo termine"),
                        BilingualText(en = "Digesting glucose in the pancreas", it = "Digerire il glucosio nel pancreas"),
                        BilingualText(en = "Acting as the brain's master circadian pacemaker synchronized by light", it = "Fungere da pacemaker circadiano centrale sincronizzato dalla luce")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Receiving direct input from retinal photoreceptors, the SCN aligns peripheral clocks across organs and tissues.",
                        it = "Ricevendo segnali diretti dai fotorecettori retinici, l'SCN coordina gli orologi periferici di organi e tessuti."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why does bright blue-enriched light late at night disrupt sleep timing?",
                        it = "Perché la luce intensa ricca di blu a tarda notte altera i tempi del sonno?"
                    ),
                    options = listOf(
                        BilingualText(en = "It activates retinal cells that signal daytime to the SCN, suppressing melatonin release", it = "Attiva cellule retiniche che segnalano il giorno all'SCN, sopprimendo il rilascio di melatonina"),
                        BilingualText(en = "It physically heats the brain above fever levels", it = "Riscalda fisicamente il cervello oltre i livelli febbrili"),
                        BilingualText(en = "It stops the heart from slowing down permanently", it = "Impedisce in modo permanente al battito cardiaco di rallentare")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Short-wavelength blue light strongly stimulates melanopsin-containing ipRGCs, shifting the circadian clock later.",
                        it = "La luce blu a corta lunghezza d'onda stimola fortemente le ipRGC con melanopsina, spostando in avanti la fase circadiana."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "sci_compounding",
            discipline = KnowledgeDiscipline.SCIENCE,
            readMinutes = 4,
            title = BilingualText(
                en = "Exponential Compounding",
                it = "Crescita esponenziale"
            ),
            hook = BilingualText(
                en = "A pond holds a single water lily whose coverage doubles every day; on day thirty, the pond is completely covered. On what day was the pond half full? Intuition guesses day fifteen—the real answer is day twenty-nine.",
                it = "In uno stagno cresce una ninfea la cui superficie raddoppia ogni giorno; al trentesimo giorno lo stagno è completamente coperto. In quale giorno era pieno a metà? L'intuito suggerisce il quindicesimo: la risposta reale è il ventinovesimo."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Growth on Top of Growth",
                        it = "Crescita sopra la crescita"
                    ),
                    body = BilingualText(
                        en = "Linear growth adds a fixed constant each step, while exponential growth multiplies by a fixed percentage—meaning every increment expands the base for the next step. Early on, an exponential curve looks deceptively flat; past the \"knee\" of the curve, gains outstrip human intuition.",
                        it = "La crescita lineare aggiunge una quantità fissa a ogni passo, mentre quella esponenziale moltiplica per una percentuale costante: ogni incremento allarga la base del passo successivo. All'inizio la curva appare ingannevolmente piatta; superato il gomito, gli incrementi travolgono l'intuito umano."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Rule of 70",
                        it = "La regola del 70"
                    ),
                    body = BilingualText(
                        en = "Dividing 70 by a steady percentage growth rate gives a quick estimate of doubling time: at 7 percent a year, a quantity doubles roughly every ten years; at 1 percent, every seventy. Across generations, tiny differences in compounding rate—2 percent versus 4 percent—open vast chasms in wealth, bacterial colonies, or viral outbreaks.",
                        it = "Dividere 70 per un tasso percentuale costante stima subito il tempo di raddoppio: al 7 per cento annuo una grandezza raddoppia ogni circa dieci anni; all'1 per cento ogni settanta. Su lunghi orizzonti, scarti minimi nel tasso—2 per cento contro 4 per cento—aprono abissi tra patrimoni, colonie batteriche o epidemie."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Nature's Hard Ceilings",
                        it = "I limiti fisici della natura"
                    ),
                    body = BilingualText(
                        en = "Pure exponential growth never continues forever in a finite world. Resource limits, competition, and negative feedback bend every real biological or market explosion into a logistic S-curve—flattening at carrying capacity or overshooting into a crash.",
                        it = "In un mondo finito la crescita esponenziale pura non dura mai all'infinito. Limiti di risorse, competizione e retroazioni negative piegano ogni esplosione biologica o di mercato in una curva logistica a S, che si stabilizza alla capacità portante o collassa dopo averla superata."
                    )
                )
            ),
            connection = BilingualText(
                en = "Compounding cuts in reverse as well: seemingly mild annual inflation erodes real purchasing power along the exact same exponential curve that builds long-term savings.",
                it = "La capitalizzazione funziona anche al contrario: un'inflazione annua apparentemente moderata erode il potere d'acquisto reale lungo la stessa curva esponenziale che fa crescere i risparmi."
            ),
            relatedLessonId = "econ_inflation",
            quoteText = BilingualText(
                en = "The greatest shortcoming of the human race is our inability to understand the exponential function.",
                it = "Il più grande limite del genere umano è la nostra incapacità di comprendere la funzione esponenziale."
            ),
            quoteAuthor = "Albert A. Bartlett",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Using the Rule of 70, roughly how many years does a quantity growing at 5 percent per year take to double?",
                        it = "Usando la regola del 70, quanti anni servono circa a una grandezza che cresce del 5 per cento l'anno per raddoppiare?"
                    ),
                    options = listOf(
                        BilingualText(en = "About 5 years", it = "Circa 5 anni"),
                        BilingualText(en = "About 35 years", it = "Circa 35 anni"),
                        BilingualText(en = "About 14 years", it = "Circa 14 anni")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "70 divided by 5 equals 14, closely matching the exact compounding doubling time of 14.2 years.",
                        it = "70 diviso 5 fa 14, un'ottima approssimazione del tempo esatto di raddoppio pari a 14,2 anni."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did the water lily pond go from half full to completely full in just one day?",
                        it = "Perché lo stagno di ninfee passò da mezzo pieno a completamente pieno in un solo giorno?"
                    ),
                    options = listOf(
                        BilingualText(en = "Each doubling step adds as much area as all prior days combined", it = "Ogni raddoppio aggiunge tanta superficie quanta quella accumulata in tutti i giorni precedenti messi insieme"),
                        BilingualText(en = "The lily's growth rate suddenly accelerated on day twenty-nine", it = "Il tasso di crescita della ninfea accelerò all'improvviso il ventinovesimo giorno"),
                        BilingualText(en = "The pond shrank overnight due to evaporation", it = "Lo stagno si rimpicciolì durante la notte per evaporazione")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "At a constant doubling rate, the final doubling covers the entire remaining 50 percent—creating a sudden late surge.",
                        it = "A tasso di raddoppio costante, l'ultimo passaggio copre l'intero 50 per cento residuo, generando un'impennata improvvisa finale."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What shape typically replaces pure exponential growth when a population approaches resource limits?",
                        it = "Quale forma sostituisce di solito la crescita esponenziale pura quando una popolazione si avvicina ai limiti delle risorse?"
                    ),
                    options = listOf(
                        BilingualText(en = "A perfectly vertical line upward", it = "Una retta verticale verso l'alto"),
                        BilingualText(en = "A logistic S-curve that levels off near carrying capacity", it = "Una curva logistica a S che si stabilizza vicino alla capacità portante"),
                        BilingualText(en = "A constant straight line with zero saturation", it = "Una retta costante priva di saturazione")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Scarcity and competition introduce negative feedback that slows growth as the system nears environmental capacity.",
                        it = "Scarsità e competizione introducono retroazioni negative che rallentano la crescita man mano che ci si avvicina al limite ambientale."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "sci_cooperation",
            discipline = KnowledgeDiscipline.SCIENCE,
            readMinutes = 5,
            title = BilingualText(
                en = "Evolution of Cooperation",
                it = "Evoluzione della cooperazione"
            ),
            hook = BilingualText(
                en = "In 1980, political scientist Robert Axelrod invited game theorists, mathematicians, and biologists to pit computer strategies against one another in an iterated Prisoner's Dilemma tournament. The hands-down winner over ruthless, intricate algorithms was a four-line program called Tit for Tat.",
                it = "Nel 1980 il politologo Robert Axelrod invitò teorici dei giochi, matematici e biologi a far sfidare algoritmi in un torneo del Dilemma del Prigioniero iterato. A battere strategie spietate e complesse fu un programma di quattro righe chiamato Tit for Tat."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The One-Shot Trap",
                        it = "La trappola del gioco singolo"
                    ),
                    body = BilingualText(
                        en = "In a single-round Prisoner's Dilemma, defection dominates: whether your partner cooperates or betrays you, you score better by betraying them, leaving both players worse off than mutual cooperation. Darwin himself wrestled with the biological version of this puzzle—why would natural selection ever tolerate self-sacrifice among unrelated individuals?",
                        it = "In un Dilemma del Prigioniero a turno unico la defezione domina: che l'altro cooperi o tradisca, ti conviene tradire, lasciando entrambi in una condizione peggiore della cooperazione reciproca. Lo stesso Darwin si interrogò sulla versione biologica del dilemma: perché la selezione naturale tollererebbe l'altruismo tra individui non imparentati?"
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Shadow of the Future",
                        it = "L'ombra del futuro"
                    ),
                    body = BilingualText(
                        en = "Repeating the game changes the math completely. When players expect to meet again—what Axelrod called \"the shadow of the future\"—short-term betrayal triggers long-term retaliation. Anatol Rapoport's Tit for Tat won by uniting four traits: nice (never defects first), retaliatory (punishes betrayal immediately), forgiving (returns to cooperation once the partner does), and clear.",
                        it = "Ripetere il gioco ribalta la matematica. Quando i giocatori sanno di doversi incontrare ancora—ciò che Axelrod chiamò \"l'ombra del futuro\"—il tradimento immediato innesca ritorsioni durature. Il Tit for Tat di Anatol Rapoport vinse unendo quattro qualità: gentile (non tradisce mai per primo), pronto a reagire, disposto a perdonare e trasparente."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "From Vampire Bats to Markets",
                        it = "Dai pipistrelli ai mercati"
                    ),
                    body = BilingualText(
                        en = "Biology discovered reciprocal altruism long before game theory: female vampire bats share regurgitated blood with hungry roostmates that previously shared with them, and cut off freeloaders. In noisy real environments where mistakes happen, \"generous\" Tit for Tat—occasionally forgiving an accidental slip—prevents endless blood feuds while keeping exploiters in check.",
                        it = "La biologia ha scoperto l'altruismo reciproco ben prima della teoria dei giochi: le femmine di pipistrello vampiro condividono il sangue rigurgitato con le compagne di colonia che le avevano aiutate in passato, escludendo gli opportunisti. Nel mondo reale pieno di equivoci, un Tit for Tat \"generoso\"—che perdona occasionalmente un errore—evita faide infinite tenendo a freno gli sfruttatori."
                    )
                )
            ),
            connection = BilingualText(
                en = "Repeated interaction and credible reciprocity are the exact mechanisms that let real communities govern shared resources and escape the tragedy of the commons.",
                it = "Interazione ripetuta e reciprocità credibile sono proprio i meccanismi che permettono alle comunità reali di gestire risorse condivise evitando la tragedia dei beni comuni."
            ),
            relatedLessonId = "econ_commons",
            quoteText = BilingualText(
                en = "The foundation of cooperation is not really trust, but the durability of the relationship.",
                it = "Il fondamento della cooperazione non è davvero la fiducia, ma la durata della relazione."
            ),
            quoteAuthor = "Robert Axelrod",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What single structural change turns the Prisoner's Dilemma from mutual defection toward stable cooperation?",
                        it = "Quale singolo cambiamento strutturale sposta il Dilemma del Prigioniero dalla defezione reciproca alla cooperazione stabile?"
                    ),
                    options = listOf(
                        BilingualText(en = "Repeated future interactions between the same players", it = "Interazioni ripetute nel futuro tra gli stessi giocatori"),
                        BilingualText(en = "Hiding each player's past choices permanently", it = "Nascondere per sempre le scelte passate di ogni giocatore"),
                        BilingualText(en = "Guaranteeing the game ends immediately after round one", it = "Garantire che il gioco termini subito dopo il primo turno")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "When players expect ongoing encounters, the long-term payoff of mutual cooperation outweighs a one-time betrayal.",
                        it = "Quando i giocatori prevedono incontri futuri, il beneficio duraturo della cooperazione supera il guadagno di un tradimento isolato."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which four properties characterized Anatol Rapoport's winning Tit for Tat strategy?",
                        it = "Quali quattro proprietà caratterizzavano la strategia vincente Tit for Tat di Anatol Rapoport?"
                    ),
                    options = listOf(
                        BilingualText(en = "Unpredictable, secretive, ruthless, and unforgiving", it = "Imprevedibile, segreta, spietata e implacabile"),
                        BilingualText(en = "Passive, always cooperating even when exploited endlessly", it = "Passiva, pronta a cooperare sempre anche se sfruttata all'infinito"),
                        BilingualText(en = "Nice, retaliatory, forgiving, and transparent", it = "Gentile, pronta a reagire, disposta a perdonare e trasparente")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Tit for Tat starts cooperatively, deters exploitation immediately, restores cooperation without grudges, and is easy for partners to read.",
                        it = "Tit for Tat inizia cooperando, scoraggia subito gli abusi, ripristina la cooperazione senza rancori ed è facile da decifrare."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why can \"generous\" Tit for Tat outperform strict Tit for Tat in noisy real-world environments?",
                        it = "Perché il Tit for Tat \"generoso\" può superare il Tit for Tat rigido negli ambienti reali rumorosi?"
                    ),
                    options = listOf(
                        BilingualText(en = "It eliminates the need to remember any past behavior", it = "Elimina la necessità di ricordare qualsiasi comportamento passato"),
                        BilingualText(en = "Occasional forgiveness breaks accidental retaliation spirals caused by misread actions", it = "Un perdono occasionale spezza le spirali di ritorsione nate da equivoci o errori"),
                        BilingualText(en = "It rewards chronic defectors more than cooperators", it = "Premia i traditori cronici più dei cooperatori")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "In real life, miscommunication can trigger endless alternating revenge unless a strategy occasionally resets to cooperation.",
                        it = "Nella vita reale un malinteso può innescare vendette alternate senza fine se una strategia non reimposta occasionalmente la cooperazione."
                    )
                )
            )
        ),

        // =========================================================================
        // ECONOMICS (5)
        // =========================================================================
        KnowledgeLesson(
            id = "econ_opportunity",
            discipline = KnowledgeDiscipline.ECONOMICS,
            readMinutes = 3,
            title = BilingualText(
                en = "Opportunity Cost",
                it = "Costo opportunità"
            ),
            hook = BilingualText(
                en = "A baker's son accidentally shatters a shop window, and bystanders console the owner: \"At least the glazier gets work, and he'll spend that money at the tailor!\" In 1850, French economist Frédéric Bastiat dismantled this \"broken window fallacy\" by pointing to the invisible suit the baker never bought.",
                it = "Il figlio di un negoziante rompe per sbaglio una vetrina e i passanti consolano il padre: \"Almeno il vetraio lavorerà e spenderà quei soldi dal sarto!\". Nel 1850 l'economista francese Frédéric Bastiat smontò questa \"fallacia della finestra rotta\" indicando l'abito invisibile che il negoziante non poté più comprare."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Unseen Price Tag",
                        it = "Il prezzo invisibile"
                    ),
                    body = BilingualText(
                        en = "Opportunity cost is the value of the single best alternative you give up whenever you commit a scarce resource—money, hours, land, or attention. It is not the sum of every path not taken, only the highest-value next option forgone.",
                        it = "Il costo opportunità è il valore della migliore alternativa singola a cui rinunci ogni volta che impegni una risorsa scarsa: denaro, ore, spazio o attenzione. Non è la somma di tutte le strade scartate, ma soltanto l'opzione successiva di valore più alto a cui rinunci."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Accounting vs. Economic Cost",
                        it = "Costo contabile ed economico"
                    ),
                    body = BilingualText(
                        en = "An entrepreneur who quits a 70,000-euro job and invests personal savings in a cafe might show an accounting profit of 45,000 euros—yet earn a negative economic profit once the forgone salary and investment returns are counted. Even \"free\" time, free software, or free parking carries an implicit cost borne somewhere.",
                        it = "Un imprenditore che lascia uno stipendio da 70.000 euro per aprire un locale può chiudere l'anno con 45.000 euro di utile contabile, ma registrare una perdita economica una volta conteggiati lo stipendio e il rendimento a cui ha rinunciato. Anche il tempo \"gratis\" o un parcheggio gratuito nascondono un costo implicito."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Sunk Costs Are Not Opportunity Costs",
                        it = "Costi sommersi, non opportunità"
                    ),
                    body = BilingualText(
                        en = "Money or years already spent cannot be recovered regardless of what you do next; they are sunk costs. Rational decisions look strictly forward: compare the future payoff of staying the course against the opportunity cost of deploying your remaining time and capital elsewhere.",
                        it = "Il denaro o gli anni già spesi non tornano indietro qualunque cosa tu faccia domani: sono costi sommersi. Le scelte lucide guardano solo in avanti, confrontando il rendimento futuro del continuare con il costo opportunità di investire altrove il tempo e il capitale rimasti."
                    )
                )
            ),
            connection = BilingualText(
                en = "Because attention is strictly finite, every hour spent agonizing over externals steals from the choices inside your dichotomy of control.",
                it = "Poiché l'attenzione è strettamente finita, ogni ora spesa ad angosciarsi per eventi esterni viene sottratta alle scelte che ricadono nella tua dicotomia del controllo."
            ),
            relatedLessonId = "phil_control",
            quoteText = BilingualText(
                en = "There is only one difference between a bad economist and a good one: the bad economist confines himself to the visible effect; the good economist takes into account both the effect that can be seen and those effects that must be foreseen.",
                it = "C'è una sola differenza tra un cattivo economista e uno buono: il cattivo si limita all'effetto visibile; il buono tiene conto sia dell'effetto che si vede sia di quelli che bisogna prevedere."
            ),
            quoteAuthor = "Frédéric Bastiat",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How do economists precisely define opportunity cost?",
                        it = "Come definiscono con precisione gli economisti il costo opportunità?"
                    ),
                    options = listOf(
                        BilingualText(en = "The cash receipt printed for a purchase", it = "Lo scontrino di cassa emesso per un acquisto"),
                        BilingualText(en = "The value of the next-best alternative forgone when making a choice", it = "Il valore della migliore alternativa successiva a cui si rinuncia compiendo una scelta"),
                        BilingualText(en = "The combined total of every imaginable option you did not pick", it = "La somma di tutte le opzioni immaginabili che non hai scelto")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Opportunity cost measures only the single highest-valued alternative you would otherwise have chosen with those resources.",
                        it = "Il costo opportunità misura unicamente l'alternativa singola di maggior valore che avresti scelto con le stesse risorse."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What error sits at the heart of Bastiat's \"broken window fallacy\"?",
                        it = "Quale errore sta al centro della \"fallacia della finestra rotta\" di Bastiat?"
                    ),
                    options = listOf(
                        BilingualText(en = "Counting visible repair spending while ignoring the productive goods the owner can no longer buy", it = "Contare la spesa visibile per la riparazione ignorando i beni produttivi che il proprietario non potrà più acquistare"),
                        BilingualText(en = "Assuming glassmakers spend their wages too slowly", it = "Supporre che i vetrai spendano il proprio salario troppo lentamente"),
                        BilingualText(en = "Forgetting to include sales tax on replacement glass", it = "Dimenticare di includere le imposte sul vetro sostitutivo")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Destruction merely diverts spending from new value creation to replacing what was lost, leaving society poorer by one window.",
                        it = "La distruzione dirotta la spesa dalla creazione di nuovo valore alla sostituzione di ciò che è andato perso, lasciando la società più povera di una vetrina."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "You already paid 60 euros for a non-refundable concert ticket, then fall ill with a fever. Which cost matters when deciding whether to attend?",
                        it = "Hai già speso 60 euro per un biglietto non rimborsabile di un concerto, poi ti viene la febbre. Quale costo conta per decidere se andare?"
                    ),
                    options = listOf(
                        BilingualText(en = "The 60 euros already paid, because losing money is unacceptable", it = "I 60 euro già spesi, perché perdere denaro è inaccettabile"),
                        BilingualText(en = "Only the price the venue paid to hire the band", it = "Solo il compenso pagato dal locale per ingaggiare la band"),
                        BilingualText(en = "Only the forward-looking trade-off between tonight's discomfort and resting at home", it = "Solo il bilancio futuro tra il disagio della serata e il riposo a casa")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "The 60 euros is a sunk cost—gone whether you stay or go—so only future well-being and forgone rest should guide the choice.",
                        it = "I 60 euro sono un costo sommerso—persi comunque tu scelga—quindi devono contare solo il benessere futuro e il riposo cui rinunceresti."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "econ_comparative",
            discipline = KnowledgeDiscipline.ECONOMICS,
            readMinutes = 5,
            title = BilingualText(
                en = "Comparative Advantage",
                it = "Vantaggio comparato"
            ),
            hook = BilingualText(
                en = "Suppose the best neurosurgeon in the city is also the fastest typist in her hospital. Should she spend half her week typing patient notes because she beats her assistant at both tasks? David Ricardo's 1817 insight explains why she—and entire nations—grow richer by delegating even what they do better.",
                it = "Immagina che la migliore neurochirurga della città sia anche la dattilografa più veloce del suo ospedale. Dovrebbe passare metà settimana a battere referti solo perché supera il suo assistente in entrambi i compiti? L'intuizione di David Ricardo del 1817 spiega perché lei—e intere nazioni—si arricchiscono delegando persino ciò in cui sono più brave."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Absolute vs. Comparative",
                        it = "Assoluto contro comparato"
                    ),
                    body = BilingualText(
                        en = "Absolute advantage means producing a good with fewer total hours or resources; comparative advantage means producing it at a lower opportunity cost. In Ricardo's classic model, even if Portugal made both wine and cloth using less labor than England, Portugal still gained by specializing in wine—where its relative edge was widest—and trading for English cloth.",
                        it = "Il vantaggio assoluto significa produrre un bene con meno ore o risorse totali; il vantaggio comparato significa produrlo a un costo opportunità minore. Nel modello classico di Ricardo, anche se il Portogallo produceva sia vino sia tessuti con meno lavoro dell'Inghilterra, guadagnava comunque specializzandosi nel vino—dove il margine relativo era più ampio—e scambiandolo con i tessuti inglesi."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Positive-Sum Trade",
                        it = "Commercio a somma positiva"
                    ),
                    body = BilingualText(
                        en = "Mercantilists treated trade as zero-sum warfare where one nation's gain was another's loss. Specialization by comparative advantage expands total combined output from the exact same labor pool, letting both parties consume beyond what either could produce in isolation.",
                        it = "I mercantilisti trattavano il commercio come una guerra a somma zero in cui il guadagno di uno era la perdita dell'altro. Specializzarsi secondo il vantaggio comparato espande la produzione totale a parità di forza lavoro, permettendo a entrambe le parti di consumare più di quanto ciascuna produrrebbe da sola."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Real-World Frictions",
                        it = "Gli attriti del mondo reale"
                    ),
                    body = BilingualText(
                        en = "Textbook models assume workers retrain effortlessly and supply lines never snap. In practice, sudden trade shifts create concentrated losses for displaced local industries—even when consumers benefit broadly—and hyper-specialization in vital goods like semiconductors or antibiotics can expose countries to geopolitical shocks.",
                        it = "I modelli da manuale presumono che i lavoratori si riconvertano senza attrito e che le filiere non si spezzino mai. Nella realtà, i mutamenti commerciali concentrano perdite dolorose su specifici settori locali—anche a fronte di benefici diffusi per i consumatori—e l'iperspecializzazione in beni vitali come semiconduttori o antibiotici espone a shock geopolitici."
                    )
                )
            ),
            connection = BilingualText(
                en = "Long before Ricardo wrote down the arithmetic, transcontinental Silk Road networks generated prosperity by linking regions with wildly different relative costs in silk, horses, silver, and glass.",
                it = "Molto prima che Ricardo scrivesse l'aritmetica, le reti delle Vie della Seta generarono prosperità collegando regioni con costi relativi diversissimi per seta, cavalli, argento e vetro."
            ),
            relatedLessonId = "hist_silk_road",
            quoteText = BilingualText(
                en = "Under a system of perfectly free commerce, each country naturally devotes its capital and labour to such employments as are most beneficial to each.",
                it = "In un sistema di commercio perfettamente libero, ogni paese dedica naturalmente il proprio capitale e il proprio lavoro agli impieghi più vantaggiosi per ciascuno."
            ),
            quoteAuthor = "David Ricardo",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why should the world-class surgeon hire an assistant to type notes even if the surgeon types faster?",
                        it = "Perché la chirurga di fama mondiale dovrebbe assumere un assistente per i referti anche se scrive a macchina più velocemente?"
                    ),
                    options = listOf(
                        BilingualText(en = "Because the assistant has an absolute advantage in surgery", it = "Perché l'assistente ha un vantaggio assoluto nella chirurgia"),
                        BilingualText(en = "Because typing carries a zero opportunity cost for the surgeon", it = "Perché scrivere al computer ha costo opportunità zero per la chirurga"),
                        BilingualText(en = "Because the surgeon's opportunity cost of typing—forgone surgeries—is far higher than the assistant's", it = "Perché il costo opportunità della chirurga nel battere referti—gli interventi persi—è molto più alto di quello dell'assistente")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Each hour spent typing costs the surgeon high-value surgical output, giving the assistant a comparative advantage in typing.",
                        it = "Ogni ora spesa a scrivere costa alla chirurga interventi ad altissimo valore, assegnando all'assistente il vantaggio comparato nella battitura."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In David Ricardo's trade theory, what determines which good a country should export?",
                        it = "Nella teoria di David Ricardo, cosa determina quale bene un paese dovrebbe esportare?"
                    ),
                    options = listOf(
                        BilingualText(en = "Only whether it uses less total labor than every rival on Earth", it = "Solo se impiega meno lavoro totale di qualsiasi altro rivale al mondo"),
                        BilingualText(en = "Which good it produces at a lower relative opportunity cost compared to trading partners", it = "Il bene che produce a un costo opportunità relativo più basso rispetto ai partner commerciali"),
                        BilingualText(en = "Which good has the heaviest shipping weight", it = "Il bene che pesa di più durante il trasporto")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Comparative advantage compares domestic trade-offs between goods, not absolute productivity alone.",
                        it = "Il vantaggio comparato confronta i trade-off interni tra beni, non la sola produttività assoluta."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What real-world caveat complicates pure textbook comparative advantage?",
                        it = "Quale limite del mondo reale complica il vantaggio comparato da manuale?"
                    ),
                    options = listOf(
                        BilingualText(en = "Concentrated job displacement and strategic vulnerability in critical supply chains", it = "Perdite occupazionali concentrate e vulnerabilità strategiche nelle filiere critiche"),
                        BilingualText(en = "Trade always reduces total combined global production", it = "Il commercio riduce sempre la produzione globale complessiva"),
                        BilingualText(en = "Countries can only ever hold a comparative advantage in agricultural crops", it = "I paesi possono avere vantaggio comparato solo nei prodotti agricoli")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "While specialization raises aggregate output, transition costs fall unevenly and over-reliance on single suppliers creates strategic risk.",
                        it = "Pur aumentando la produzione aggregata, i costi di transizione colpiscono in modo diseguale e la dipendenza da pochi fornitori crea rischi strategici."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "econ_commons",
            discipline = KnowledgeDiscipline.ECONOMICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Tragedy of the Commons",
                it = "Tragedia dei beni comuni"
            ),
            hook = BilingualText(
                en = "For five centuries, Newfoundland's Grand Banks teemed with Atlantic cod so dense that sailors claimed you could lower a basket and haul it up full of fish. By 1992, industrial trawlers competing on the open ocean had collapsed the stock by over ninety-nine percent, forcing Canada to close the fishery indefinitely.",
                it = "Per cinque secoli i Grandi Banchi di Terranova pullularono di merluzzi al punto che i marinai dicevano bastasse calare un cesto per tirarlo su pieno. Nel 1992 i pescherecci industriali in gara sull'oceano aperto avevano ridotto lo stock di oltre il novantanove per cento, costringendo il Canada a chiudere la pesca a tempo indeterminato."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Private Gain, Shared Ruin",
                        it = "Guadagno privato, danno comune"
                    ),
                    body = BilingualText(
                        en = "Building on nineteenth-century economist William Forster Lloyd, ecologist Garrett Hardin popularized the dilemma in 1968: on an ungoverned pasture open to all herders, adding one extra cow gives the individual herder the full profit of that animal while spreading the cost of overgrazing across everyone. Rational self-interest destroys the shared resource.",
                        it = "Riprendendo l'economista ottocentesco William Forster Lloyd, l'ecologo Garrett Hardin rese celebre il dilemma nel 1968: su un pascolo privo di regole aperto a tutti, aggiungere una mucca dà al singolo pastore l'intero profitto dell'animale ma ripartisce su tutti il danno del sovrapascolo. L'interesse individuale razionale distrugge la risorsa condivisa."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Rivalrous Yet Non-Excludable",
                        it = "Rivali ma non escludibili"
                    ),
                    body = BilingualText(
                        en = "Economists call these \"common-pool resources\": they are rivalrous (one boat's catch leaves fewer fish for the next) yet hard to fence off (non-excludable). High-seas fisheries, underground aquifers, orbital space debris, and Earth's carbon-absorbing atmosphere all share this dangerous pairing.",
                        it = "Gli economisti le definiscono \"risorse comuni\": sono rivali nel consumo (il pescato di una barca lascia meno pesci alla successiva) ma difficili da recintare (non escludibili). Pesca d'altura, falde acquifere, detriti spaziali in orbita e capacità dell'atmosfera di assorbire carbonio condividono questa combinazione critica."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Elinor Ostrom's Third Way",
                        it = "La terza via di Elinor Ostrom"
                    ),
                    body = BilingualText(
                        en = "Hardin assumed only two escapes existed: privatization or top-down state control. Nobel laureate Elinor Ostrom proved him incomplete by studying Alpine pastures, Japanese forests, and Spanish irrigation tribunals that thrived for centuries through polycentric self-governance—clear membership boundaries, local monitoring, and graduated sanctions.",
                        it = "Hardin riteneva esistessero solo due vie d'uscita: privatizzazione o controllo statale centralizzato. Il premio Nobel Elinor Ostrom dimostrò che mancava una terza via studiando pascoli alpini, foreste giapponesi e tribunali idrici spagnoli prosperati per secoli grazie all'autogoverno comunitario: confini chiari, monitoraggio locale e sanzioni graduali."
                    )
                )
            ),
            connection = BilingualText(
                en = "Major transboundary river systems operate as geopolitical commons where upstream dams and irrigation can impose downstream scarcity unless anchored by binding basin treaties.",
                it = "I grandi bacini fluviali transfrontalieri operano come beni comuni geopolitici in cui dighe e prelievi a monte possono generare scarsità a valle senza trattati vincolanti condivisi."
            ),
            relatedLessonId = "geo_rivers",
            quoteText = BilingualText(
                en = "Freedom in a commons brings ruin to all.",
                it = "La libertà in un bene comune porta alla rovina di tutti."
            ),
            quoteAuthor = "Garrett Hardin",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which two economic traits define a common-pool resource vulnerable to the tragedy of the commons?",
                        it = "Quali due caratteristiche economiche definiscono una risorsa comune esposta alla tragedia dei beni comuni?"
                    ),
                    options = listOf(
                        BilingualText(en = "Rivalrous in consumption and difficult to exclude users from", it = "Rivale nel consumo e difficile da rendere escludibile"),
                        BilingualText(en = "Unlimited in supply and strictly fenced by private deeds", it = "Illimitata nella disponibilità e rigidamente recintata da titoli privati"),
                        BilingualText(en = "Non-rivalrous like a radio broadcast and effortless to meter", it = "Non rivale come una trasmissione radio e facilissima da tariffare")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "When anyone can extract freely yet each unit taken reduces what remains for others, uncoordinated extraction leads to depletion.",
                        it = "Quando chiunque può prelevare liberamente ma ogni unità sottratta riduce ciò che resta agli altri, il prelievo scoordinato porta all'esaurimento."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why does each individual herder add cattle even when they know the shared pasture is nearing collapse?",
                        it = "Perché ogni singolo pastore aggiunge bestiame anche sapendo che il pascolo comune è vicino al collasso?"
                    ),
                    options = listOf(
                        BilingualText(en = "Because herders are unaware that grass can run out", it = "Perché i pastori ignorano che l'erba possa finire"),
                        BilingualText(en = "Because each captures 100 percent of the added cow's value while bearing only a fraction of the grazing damage", it = "Perché ciascuno incassa il 100 per cento del valore della mucca aggiunta sostenendo solo una frazione del danno al pascolo"),
                        BilingualText(en = "Because adding more cattle magically increases rainfall", it = "Perché aggiungere bestiame aumenta magicamente le piogge")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Concentrated private benefits paired with diffused shared costs create a perverse incentive to over-extract.",
                        it = "Benefici privati concentrati uniti a costi condivisi diffusi generano un incentivo perverso allo sfruttamento eccessivo."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What did Elinor Ostrom demonstrate about managing shared resources?",
                        it = "Cosa dimostrò Elinor Ostrom sulla gestione delle risorse condivise?"
                    ),
                    options = listOf(
                        BilingualText(en = "All shared pastures inevitably collapse within ten years", it = "Tutti i pascoli condivisi collassano inevitabilmente entro dieci anni"),
                        BilingualText(en = "Only distant national bureaucracies can prevent overfishing", it = "Solo lontane burocrazie nazionali possono impedire la pesca eccessiva"),
                        BilingualText(en = "Local communities can sustainably govern commons using clear rules, monitoring, and graduated sanctions", it = "Le comunità locali possono gestire in modo sostenibile i beni comuni con regole chiare, monitoraggio e sanzioni graduali")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Ostrom distinguished open-access free-for-alls from well-governed commons with accountable local institutions.",
                        it = "Ostrom distinse le risorse ad accesso libero privo di regole dai beni comuni ben governati da istituzioni locali responsabili."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "econ_asymmetry",
            discipline = KnowledgeDiscipline.ECONOMICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Asymmetric Information",
                it = "Asimmetria informativa"
            ),
            hook = BilingualText(
                en = "Drive a brand-new car off the dealership lot and it instantly loses a chunk of its resale value—not because the engine aged in five minutes, but because any buyer looking at a nearly new car for sale immediately suspects you discovered a hidden defect.",
                it = "Porta un'auto nuova fuori dal concessionario e in un istante perde una fetta del suo valore di rivendita: non perché il motore sia invecchiato in cinque minuti, ma perché qualunque acquirente di fronte a un'auto quasi nuova in vendita sospetta subito che tu abbia scoperto un difetto nascosto."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Akerlof's Market for Lemons",
                        it = "Il mercato dei \"bidoni\" di Akerlof"
                    ),
                    body = BilingualText(
                        en = "In his landmark 1970 paper (rejected three times before winning the 2001 Nobel Prize), George Akerlof modeled used cars where sellers know true quality—\"peaches\" versus faulty \"lemons\"—while buyers only know the average. Because buyers refuse to pay top price without certainty, owners of good cars exit the market, dragging average quality and prices down in a death spiral called adverse selection.",
                        it = "Nel celebre articolo del 1970 (rifiutato tre volte prima di valergli il Nobel 2001), George Akerlof modellò il mercato delle auto usate in cui i venditori conoscono la qualità reale—auto sane contro \"bidoni\"—mentre gli acquirenti conoscono solo la media. Non potendo distinguere, i compratori offrono un prezzo medio: i proprietari di auto buone si ritirano, innescando una spirale al ribasso detta selezione avversa."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Hidden Action: Moral Hazard",
                        it = "Azione nascosta: azzardo morale"
                    ),
                    body = BilingualText(
                        en = "Asymmetry strikes after a contract is signed, too. Moral hazard occurs when one party takes riskier behavior because another party absorbs the downside—from drivers ignoring maintenance under full zero-deductible insurance to financial institutions taking reckless bets expecting a taxpayer bailout.",
                        it = "L'asimmetria colpisce anche dopo la firma di un contratto. L'azzardo morale emerge quando una parte assume comportamenti più rischiosi perché il danno ricade su altri: dall'automobilista distratto protetto da una polizza senza franchigia alle banche che fanno scommesse temerarie confidando in un salvataggio pubblico."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Signaling & Screening",
                        it = "Segnalazione e selezione"
                    ),
                    body = BilingualText(
                        en = "Real markets survive asymmetry through institutions analyzed by Nobel co-laureates Michael Spence and Joseph Stiglitz. Informed sellers use costly, hard-to-fake signals—multi-year warranties, independent inspections, or brand reputations—while uninformed buyers design screening tools like insurance deductibles and staged trial periods.",
                        it = "I mercati reali sopravvivono all'asimmetria tramite strumenti studiati dai co-vincitori del Nobel Michael Spence e Joseph Stiglitz. I venditori informati usano segnali costosi e difficili da falsificare—garanzie pluriennali, perizie indipendenti, reputazione del marchio—mentre i compratori adottano meccanismi di screening come franchigie e periodi di prova."
                    )
                )
            ),
            connection = BilingualText(
                en = "Markets unravel when buyers cannot judge hidden product quality; human judgment falters in a parallel way under the Dunning-Kruger effect, when lack of skill hides our own errors from view.",
                it = "I mercati si inceppano quando chi compra non riesce a valutare la qualità nascosta; il giudizio umano vacilla in modo analogo nell'effetto Dunning-Kruger, quando la mancanza di competenza ci nasconde i nostri stessi errori."
            ),
            relatedLessonId = "psy_dunning",
            quoteText = BilingualText(
                en = "Dishonest dealings tend to drive honest dealings out of the market.",
                it = "Gli affari disonesti tendono a scacciare quelli onesti dal mercato."
            ),
            quoteAuthor = "George A. Akerlof",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What happens during \"adverse selection\" in Akerlof's used-car market?",
                        it = "Cosa accade nella \"selezione avversa\" del mercato delle auto usate di Akerlof?"
                    ),
                    options = listOf(
                        BilingualText(en = "Buyers eagerly pay premium prices for defective vehicles", it = "Gli acquirenti pagano volentieri prezzi elevati per veicoli difettosi"),
                        BilingualText(en = "Buyer uncertainty depresses offers, driving high-quality sellers out and leaving mostly lemons", it = "L'incertezza dei compratori abbassa le offerte, spingendo fuori i venditori di auto buone e lasciando soprattutto bidoni"),
                        BilingualText(en = "Dealerships eliminate all warranties to boost prices", it = "I concessionari eliminano ogni garanzia per alzare i prezzi")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Because buyers price in the risk of getting a lemon, owners of reliable cars refuse to sell at a discount, shrinking the pool of good cars.",
                        it = "Poiché chi compra sconta nel prezzo il rischio di un bidone, chi possiede auto affidabili rinuncia a vendere, riducendo la quota di veicoli validi."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which situation is a classic example of moral hazard?",
                        it = "Quale situazione rappresenta un esempio classico di azzardo morale?"
                    ),
                    options = listOf(
                        BilingualText(en = "A shopper comparing prices across three grocery stores", it = "Un cliente che confronta i prezzi in tre supermercati"),
                        BilingualText(en = "A seller hiding a cracked engine block before a sale", it = "Un venditore che nasconde un motore incrinato prima della vendita"),
                        BilingualText(en = "A borrower taking excessive risks after receiving a guarantee that losses will be covered by someone else", it = "Un debitore che assume rischi eccessivi dopo aver ottenuto la garanzia che le perdite saranno coperte da altri")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Adverse selection involves hidden traits before a deal, whereas moral hazard involves hidden risk-taking after protection is in place.",
                        it = "La selezione avversa riguarda caratteristiche nascoste prima dell'accordo, mentre l'azzardo morale riguarda comportamenti rischiosi dopo aver ottenuto una copertura."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why does a comprehensive five-year manufacturer warranty work as a credible market signal?",
                        it = "Perché una garanzia quinquennale completa del produttore funziona come segnale credibile di mercato?"
                    ),
                    options = listOf(
                        BilingualText(en = "Offering it is far cheaper for makers of reliable goods than for makers of defective ones", it = "Offrirla costa molto meno a chi produce beni affidabili rispetto a chi produce beni difettosi"),
                        BilingualText(en = "Warranties are legally non-binding marketing slogans", it = "Le garanzie sono slogan pubblicitari privi di valore legale"),
                        BilingualText(en = "It hides the true price of the product from customers", it = "Nasconde ai clienti il prezzo reale del prodotto")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "A signal is credible when faking it is prohibitively expensive for low-quality sellers due to expected repair payouts.",
                        it = "Un segnale è credibile quando imitarlo risulta troppo costoso per chi vende bassa qualità, a causa dei rimborsi e delle riparazioni attese."
                    )
                )
            )
        ),
        KnowledgeLesson(
            id = "econ_inflation",
            discipline = KnowledgeDiscipline.ECONOMICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Inflation & Purchasing Power",
                it = "Inflazione e potere d'acquisto"
            ),
            hook = BilingualText(
                en = "In Weimar Germany during autumn 1923, factory workers were paid twice a day and rushed straight to bakeries because the price of a loaf of bread could double between breakfast and dinner. Extreme hyperinflation makes visible in hours what ordinary inflation does quietly over decades.",
                it = "Nella Germania di Weimar dell'autunno 1923 gli operai venivano pagati due volte al giorno e correvano subito dal fornaio perché il prezzo di una pagnotta poteva raddoppiare tra colazione e cena. L'iperinflazione estrema rende visibile in poche ore ciò che l'inflazione ordinaria compie silenziosamente in decenni."
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "A Shrinking Measuring Stick",
                        it = "Un metro che si accorcia"
                    ),
                    body = BilingualText(
                        en = "Inflation is not the jump of one single product's price, but a broad, sustained decline in what one unit of currency can buy across an entire basket of goods and services. Even at a calm 3 percent a year, cash sitting idle loses nearly half its real purchasing power over twenty-four years.",
                        it = "L'inflazione non è il rincaro di un singolo prodotto, ma un calo diffuso e prolungato di ciò che un'unità di moneta può acquistare su un intero paniere di beni e servizi. Anche a un mite 3 per cento annuo, il contante fermo perde quasi metà del proprio potere d'acquisto reale in ventiquattro anni."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Demand Pull, Cost Push, Expectations",
                        it = "Domanda, costi e aspettative"
                    ),
                    body = BilingualText(
                        en = "Prices surge broadly when total spending outruns an economy's productive capacity (demand-pull), when critical inputs like energy or shipping spike abruptly (cost-push), or when money creation vastly outpaces output. Once households and firms expect high inflation to persist, workers demand pre-emptive raises and businesses raise prices early—making expectations self-fulfilling.",
                        it = "I prezzi salgono in modo diffuso quando la spesa supera la capacità produttiva (inflazione da domanda), quando rincari energetici o logistici colpiscono l'offerta (da costi), o quando l'espansione monetaria supera la produzione reale. Se famiglie e imprese si aspettano inflazione persistente, chiedono aumenti e ritoccano i listini in anticipo, rendendo le aspettative autoavveranti."
                    )
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Nominal vs. Real Returns",
                        it = "Rendimento nominale e reale"
                    ),
                    body = BilingualText(
                        en = "Money illusion tricks people into celebrating a 4 percent raise during 6 percent inflation, even though their real purchasing power fell by roughly 2 percent. Unexpected inflation also silently redistributes wealth—benefiting borrowers repaying fixed-rate debt in cheaper currency while eroding savers holding fixed-income cash or bonds.",
                        it = "L'illusione monetaria porta a festeggiare un aumento salariale del 4 per cento con l'inflazione al 6 per cento, anche se il potere d'acquisto reale è sceso di circa il 2 per cento. L'inflazione inattesa ridistribuisce inoltre ricchezza in silenzio: avvantaggia chi rimborsa debiti a tasso fisso con moneta svalutata e penalizza i risparmiatori con contanti o cedole fisse."
                    )
                )
            ),
            connection = BilingualText(
                en = "The shift from the Bretton Woods gold-anchored system to modern floating fiat currencies in 1971 made central bank independence and inflation expectations the primary anchors of price stability.",
                it = "Il passaggio dal sistema di Bretton Woods ancorato all'oro alle moderne valute fiat del 1971 ha reso l'indipendenza delle banche centrali e le aspettative di inflazione il principale presidio della stabilità dei prezzi."
            ),
            relatedLessonId = "hist_bretton",
            quoteText = BilingualText(
                en = "By a continuing process of inflation, governments can confiscate, secretly and unobserved, an important part of the wealth of their citizens.",
                it = "Attraverso un processo continuo di inflazione, i governi possono confiscare, segretamente e senza farsi notare, una parte importante della ricchezza dei loro cittadini."
            ),
            quoteAuthor = "John Maynard Keynes",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "If your salary increases by 3 percent in a year while overall inflation is 5 percent, what happened to your real purchasing power?",
                        it = "Se il tuo stipendio cresce del 3 per cento in un anno mentre l'inflazione generale è al 5 per cento, cosa accade al tuo potere d'acquisto reale?"
                    ),
                    options = listOf(
                        BilingualText(en = "It rose by 3 percent", it = "È aumentato del 3 per cento"),
                        BilingualText(en = "It rose by 8 percent", it = "È aumentato dell'8 per cento"),
                        BilingualText(en = "It fell by roughly 2 percent", it = "È diminuito di circa il 2 per cento")
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Real change subtracts inflation from nominal growth: earning 3 percent more while prices climb 5 percent leaves you able to buy less.",
                        it = "La variazione reale sottrae l'inflazione alla crescita nominale: guadagnare il 3 per cento in più mentre i prezzi salgono del 5 per cento riduce ciò che puoi acquistare."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Who typically gains financially from an unexpected surge in inflation?",
                        it = "Chi trae di solito un vantaggio finanziario da un'impennata inattesa dell'inflazione?"
                    ),
                    options = listOf(
                        BilingualText(en = "Borrowers repaying long-term fixed-rate loans in less valuable currency", it = "I debitori che rimborsano prestiti a lungo termine a tasso fisso con moneta svalutata"),
                        BilingualText(en = "Savers holding large balances in zero-interest cash", it = "I risparmiatori che tengono grandi somme in contanti a tasso zero"),
                        BilingualText(en = "Lenders collecting fixed nominal interest payments", it = "I creditori che incassano interessi nominali fissi")
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Fixed debt obligations shrink in real terms when prices and nominal incomes rise faster than anticipated.",
                        it = "Le rate di un debito a tasso fisso pesano meno in termini reali quando prezzi e redditi nominali salgono più del previsto."
                    )
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do central banks closely watch public inflation expectations?",
                        it = "Perché le banche centrali sorvegliano con grande attenzione le aspettative di inflazione del pubblico?"
                    ),
                    options = listOf(
                        BilingualText(en = "Expectations have no measurable link to actual pricing", it = "Le aspettative non hanno alcun legame misurabile con i prezzi reali"),
                        BilingualText(en = "If workers and firms expect lasting price hikes, preemptive wage and price setting can lock inflation in", it = "Se lavoratori e imprese si aspettano rincari duraturi, aumenti preventivi di salari e listini possono rendere l'inflazione persistente"),
                        BilingualText(en = "High expectations automatically lower energy costs", it = "Aspettative elevate abbassano automaticamente i costi dell'energia")
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Anchored expectations help stabilize wages and contracts, whereas unanchored expectations fuel a self-reinforcing wage-price spiral.",
                        it = "Aspettative ancorate stabilizzano salari e contratti, mentre aspettative disancorate alimentano una spirale prezzi-salari autoalimentata."
                    )
                )
            )
        )
    )
}
