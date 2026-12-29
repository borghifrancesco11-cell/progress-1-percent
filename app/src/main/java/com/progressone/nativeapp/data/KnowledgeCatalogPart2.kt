package com.progressone.nativeapp.data

internal object KnowledgeCatalogPart2 {
    val lessons: List<KnowledgeLesson> = listOf(
        // =========================================================================
        // GEOPOLITICS (5 lessons)
        // =========================================================================
        KnowledgeLesson(
            id = "geo_chokepoints",
            discipline = KnowledgeDiscipline.GEOPOLITICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Maritime Chokepoints",
                it = "Stretti marittimi strategici",
            ),
            hook = BilingualText(
                en = "In March 2021, a single 400-meter container ship wedged sideways in the Suez Canal and froze nearly ten billion dollars of daily global trade for six days. Globalization feels borderless on a screen, yet roughly 80 percent of world merchandise volume still squeezes through a handful of narrow sea lanes.",
                it = "Nel marzo 2021, una sola portacontainer lunga 400 metri si incagliò di traverso nel Canale di Suez e bloccò per sei giorni quasi dieci miliardi di dollari di commercio quotidiano. La globalizzazione sembra senza confini su uno schermo, ma circa l'80 per cento del volume delle merci mondiali passa ancora attraverso una manciata di stretti corridoi marittimi.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Geography as Leverage",
                        it = "La geografia come leva",
                    ),
                    body = BilingualText(
                        en = "Corridors like the Strait of Hormuz, the Strait of Malacca, Bab el-Mandeb, and the Turkish Straits compress vast ocean routes into channels only kilometers wide. Roughly a fifth of global petroleum liquids transits Hormuz, while a huge share of East Asian trade funnels through Malacca. Controlling or threatening these narrows grants outsized strategic leverage even to smaller littoral states.",
                        it = "Passaggi come lo Stretto di Hormuz, lo Stretto di Malacca, Bab el-Mandeb e gli Stretti Turchi comprimono immense rotte oceaniche in canali larghi pochi chilometri. Circa un quinto del petrolio mondiale transita per Hormuz, mentre una quota decisiva del commercio est-asiatico converge su Malacca. Controllare o minacciare questi imbuti conferisce una leva strategica sproporzionata anche a Stati rivieraschi di dimensioni modeste.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Cost of Rerouting",
                        it = "Il costo delle deviazioni",
                    ),
                    body = BilingualText(
                        en = "Bypassing a disrupted chokepoint adds weeks at sea, burns extra bunker fuel, and sends maritime insurance premiums surging. Diverting vessels from Suez around the Cape of Good Hope extends an Asia-to-Europe voyage by roughly 10 to 14 days. Because modern supply chains carry thin inventories, brief blockages quickly ripple into stalled factories and higher prices.",
                        it = "Aggirare uno stretto interrotto aggiunge settimane di navigazione, aumenta il consumo di carburante e fa impennare i premi assicurativi marittimi. Deviare le navi da Suez intorno al Capo di Buona Speranza allunga la rotta Asia-Europa di circa 10-14 giorni. Poiché le filiere moderne operano con scorte ridotte, anche brevi blocchi si propagano rapidamente in ritardi industriali e rincari.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Hedges and Limits",
                        it = "Alternative e limiti",
                    ),
                    body = BilingualText(
                        en = "Major powers invest heavily to soften single-point vulnerability through overland pipelines, rail corridors, and strategic reserves. Saudi Arabia's East-West pipeline and China's overland energy links are designed to hedge against maritime blockades. Yet moving bulk cargo by sea remains far cheaper per ton than land freight, keeping chokepoints central to statecraft.",
                        it = "Le grandi potenze investono molto per attenuare le vulnerabilità da singolo snodo tramite oleodotti terrestri, corridoi ferroviari e riserve strategiche. L'oleodotto saudita Est-Ovest e i collegamenti energetici terrestri della Cina servono a proteggersi da eventuali blocchi navali. Tuttavia il trasporto marittimo resta molto più economico per tonnellata rispetto a quello terrestre, mantenendo gli stretti al centro della geopolitica.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Just as ancient empires taxed mountain passes and oasis cities along the Silk Road, modern powers compete over maritime narrows where global commerce must funnel.",
                it = "Proprio come gli imperi antichi tassavano i passi montani e le città-oasi lungo la Via della Seta, le potenze moderne competono sugli stretti marittimi in cui il commercio globale è costretto a confluire.",
            ),
            relatedLessonId = "hist_silk_road",
            quoteText = BilingualText(
                en = "Whosoever commands the sea commands the trade; whosoever commands the trade of the world commands the riches of the world, and consequently the world itself.",
                it = "Chi comanda il mare comanda il commercio; chi comanda il commercio del mondo comanda le ricchezze del mondo, e quindi il mondo stesso.",
            ),
            quoteAuthor = "Sir Walter Raleigh",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do maritime chokepoints give littoral states disproportionate geopolitical leverage?",
                        it = "Perché gli stretti marittimi danno agli Stati rivieraschi una leva geopolitica sproporzionata?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "They are the only places where deep-sea fishing is profitable",
                            it = "Sono gli unici luoghi in cui la pesca d'altura è redditizia",
                        ),
                        BilingualText(
                            en = "They funnel massive volumes of global trade and energy through narrow, hard-to-bypass channels",
                            it = "Convogliano enormi volumi di commercio ed energia attraverso canali angusti e difficili da aggirare",
                        ),
                        BilingualText(
                            en = "International law forbids alternative shipping lanes around continents",
                            it = "Il diritto internazionale vieta rotte commerciali alternative intorno ai continenti",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Concentrating global trade into a narrow corridor makes disruption costly and gives local actors outsized strategic influence.",
                        it = "Concentrare il commercio globale in un corridoio ristretto rende costosa ogni interruzione e amplifica l'influenza degli attori locali.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the main operational consequence of rerouting Asia-Europe vessels from Suez around the Cape of Good Hope?",
                        it = "Qual è la principale conseguenza operativa del deviare le navi Asia-Europa da Suez al Capo di Buona Speranza?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Ships must unload half their cargo before crossing the Atlantic",
                            it = "Le navi devono scaricare metà del carico prima di attraversare l'Atlantico",
                        ),
                        BilingualText(
                            en = "Voyage time shortens because ocean currents are faster",
                            it = "Il tempo di viaggio si riduce perché le correnti oceaniche sono più veloci",
                        ),
                        BilingualText(
                            en = "Transit lengthens by roughly 10 to 14 days, raising fuel and supply-chain costs",
                            it = "Il transito si allunga di circa 10-14 giorni, aumentando i costi di carburante e logistica",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Sailing around southern Africa adds thousands of kilometers, straining lean schedules and inflating freight costs.",
                        it = "Circumnavigare l'Africa meridionale aggiunge migliaia di chilometri, mettendo sotto pressione le filiere snelle e i costi di trasporto.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why have overland pipelines and rail corridors not eliminated the strategic importance of sea chokepoints?",
                        it = "Perché oleodotti e corridoi ferroviari terrestri non hanno eliminato l'importanza strategica degli stretti marittimi?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Ocean shipping remains vastly cheaper and higher-capacity per ton than land transport",
                            it = "Il trasporto marittimo resta molto più economico e capiente per tonnellata rispetto a quello terrestre",
                        ),
                        BilingualText(
                            en = "Pipelines cannot cross international borders without UN treaties",
                            it = "Gli oleodotti non possono attraversare confini internazionali senza trattati ONU",
                        ),
                        BilingualText(
                            en = "Container ships are legally required to pass through Suez and Panama",
                            it = "Le portacontainer sono obbligate per legge a transitare per Suez e Panama",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Land links hedge risk, but nothing matches the low per-ton cost and sheer scale of maritime freight.",
                        it = "I collegamenti terrestri riducono il rischio, ma nulla eguaglia il basso costo per tonnellata e la scala del trasporto navale.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "geo_softpower",
            discipline = KnowledgeDiscipline.GEOPOLITICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Soft vs Hard Power",
                it = "Soft power e hard power",
            ),
            hook = BilingualText(
                en = "No army forced teenagers in Seoul, Nairobi, or Milan to queue for Hollywood films or adopt English idioms. Yet that quiet cultural magnetism shapes alliances, markets, and diplomatic trust just as decisively as a carrier strike group.",
                it = "Nessun esercito ha costretto adolescenti a Seul, Nairobi o Milano a fare la fila per i film di Hollywood o a usare espressioni inglesi. Eppure quel magnetismo culturale silenzioso plasma alleanze, mercati e fiducia diplomatica quanto una portaerei.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Coercion Versus Attraction",
                        it = "Coercizione contro attrazione",
                    ),
                    body = BilingualText(
                        en = "Political scientist Joseph Nye coined the term \"soft power\" in 1990 to distinguish persuasion from military and economic force. Hard power relies on sticks and carrots—troops, sanctions, and payments—to compel compliance. Soft power works by making others want the outcomes you want through culture, political values, and legitimate diplomacy.",
                        it = "Il politologo Joseph Nye coniò il termine \"soft power\" nel 1990 per distinguere la persuasione dalla forza militare ed economica. L'hard power si affida a bastone e carota — truppe, sanzioni e pagamenti — per imporre obbedienza. Il soft power agisce rendendo desiderabili i propri obiettivi attraverso cultura, valori politici e diplomazia credibile.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Credibility Constraint",
                        it = "Il vincolo della credibilità",
                    ),
                    body = BilingualText(
                        en = "Unlike tanks or tariffs, soft power cannot be manufactured solely by government ministries on command. Universities, cinema, scientific hubs, and civil society generate much of a nation's appeal precisely because foreign audiences view them as independent. When a state's actions blatantly contradict its stated ideals, propaganda rings hollow and attraction erodes quickly.",
                        it = "A differenza di carri armati o dazi, il soft power non può essere fabbricato a comando da un ministero. Università, cinema, centri scientifici e società civile generano gran parte del fascino di un Paese proprio perché percepiti come indipendenti. Quando le azioni di uno Stato contraddicono apertamente i suoi ideali dichiarati, la propaganda suona vuota e l'attrazione svanisce in fretta.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Smart Power in Practice",
                        it = "Lo smart power in pratica",
                    ),
                    body = BilingualText(
                        en = "In real statecraft, attraction rarely replaces force; the two either reinforce or undermine each other. The Marshall Plan combined hard financial capital with a compelling vision of shared recovery and open institutions across postwar Europe. Nye termed this deliberate synthesis \"smart power\": pairing credible deterrence with alliances others willingly join.",
                        it = "Nella pratica diplomatica l'attrazione raramente sostituisce la forza; le due dimensioni si rafforzano o si sabotano a vicenda. Il Piano Marshall unì ingenti capitali finanziari a una visione convincente di ricostruzione condivisa e istituzioni aperte nell'Europa postbellica. Nye chiamò questa sintesi \"smart power\": abbinare deterrenza credibile ad alleanze a cui altri aderiscono volentieri.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Soft power mirrors Aristotle's ethos in classical rhetoric: audiences willingly follow a speaker—or a nation—whose character and credibility they already trust.",
                it = "Il soft power rispecchia l'ethos di Aristotele nella retorica classica: il pubblico segue volentieri un oratore — o una nazione — di cui riconosce già credibilità e autorevolezza.",
            ),
            relatedLessonId = "lit_rhetoric",
            quoteText = BilingualText(
                en = "Soft power is the ability to get what you want through attraction rather than coercion or payments.",
                it = "Il soft power è la capacità di ottenere ciò che si vuole attraverso l'attrazione piuttosto che la coercizione o il pagamento.",
            ),
            quoteAuthor = "Joseph S. Nye Jr.",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which policy tool is the clearest example of soft power rather than hard power?",
                        it = "Quale strumento politico rappresenta l'esempio più chiaro di soft power anziché di hard power?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Imposing sweeping trade tariffs on a rival's exports",
                            it = "Imporre dazi commerciali pesanti sulle esportazioni di un rivale",
                        ),
                        BilingualText(
                            en = "Deploying a naval blockade around a contested port",
                            it = "Schierare un blocco navale attorno a un porto conteso",
                        ),
                        BilingualText(
                            en = "Attracting global talent through open universities and respected cultural exports",
                            it = "Attrarre talenti globali tramite università aperte ed esportazioni culturali apprezzate",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Tariffs and blockades rely on economic or military coercion, whereas universities and culture operate through voluntary attraction.",
                        it = "Dazi e blocchi si basano sulla coercizione economica o militare, mentre università e cultura agiscono tramite attrazione volontaria.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do state propaganda campaigns often fail to generate lasting soft power?",
                        it = "Perché le campagne di propaganda statale spesso falliscono nel generare soft power duraturo?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Soft power depends on perceived credibility, which collapses when messaging clashes with actions",
                            it = "Il soft power dipende dalla credibilità percepita, che crolla quando i messaggi contraddicono i fatti",
                        ),
                        BilingualText(
                            en = "Foreign audiences cannot access state-funded media broadcasts",
                            it = "Il pubblico straniero non può accedere ai media finanziati dallo Stato",
                        ),
                        BilingualText(
                            en = "International treaties prohibit states from promoting their culture abroad",
                            it = "I trattati internazionali vietano agli Stati di promuovere la propria cultura all'estero",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Attraction rests on trust and authenticity; overt hypocrisy turns persuasion into skepticism.",
                        it = "L'attrazione si fonda su fiducia e autenticità; l'ipocrisia palese trasforma la persuasione in scetticismo.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What does Joseph Nye mean by \"smart power\"?",
                        it = "Che cosa intende Joseph Nye con \"smart power\"?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Replacing all military budgets with digital diplomacy",
                            it = "Sostituire tutti i bilanci militari con la diplomazia digitale",
                        ),
                        BilingualText(
                            en = "Strategically combining hard-power capabilities with soft-power attraction",
                            it = "Combinare strategicamente le capacità di hard power con l'attrazione del soft power",
                        ),
                        BilingualText(
                            en = "Using artificial intelligence to automate treaty negotiations",
                            it = "Usare l'intelligenza artificiale per automatizzare i negoziati dei trattati",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Smart power aligns material deterrence or incentives with legitimate institutions and cultural appeal.",
                        it = "Lo smart power coordina deterrenza materiale e incentivi con istituzioni legittime e attrattiva culturale.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "geo_rivers",
            discipline = KnowledgeDiscipline.GEOPOLITICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Rivers & Trade Geography",
                it = "Fiumi e geografia del commercio",
            ),
            hook = BilingualText(
                en = "Floating a ton of grain down the Mississippi costs a fraction of hauling it by truck or rail, a physical subsidy older than writing itself. Look at Earth from orbit at night, and the brightest ribbons of wealth still trace navigable river valleys.",
                it = "Trasportare una tonnellata di grano su chiatta lungo il Mississippi costa una frazione del trasporto su camion o ferrovia, un vantaggio fisico più antico della scrittura. Osservando la Terra di notte dall'orbita, le fasce più luminose di ricchezza ricalcano ancora le grandi valli fluviali navigabili.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Water as Cheap Infrastructure",
                        it = "L'acqua come infrastruttura",
                    ),
                    body = BilingualText(
                        en = "Buoyancy eliminates rolling friction, allowing a single river barge to move vastly more cargo per unit of energy than wheeled transport. Interconnected, gently sloping basins like the Rhine-Danube network or the Mississippi-Missouri system turn deep continental interiors into low-cost export engines. Regions endowed with ice-free, navigable rivers historically accumulated capital far faster than rugged inland plateaus.",
                        it = "La spinta idrostatica abbatte l'attrito, consentendo a una singola chiatta di spostare molto più carico per unità di energia rispetto ai mezzi su ruota. Bacini interconnessi e poco pendenti come il sistema Reno-Danubio o Mississippi-Missouri trasformano le pianure interne in motori di esportazione a basso costo. Le regioni dotate di fiumi navigabili e liberi dai ghiacci hanno storicamente accumulato capitali molto più in fretta degli altopiani interni.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Why Length Deceives",
                        it = "Perché la lunghezza inganna",
                    ),
                    body = BilingualText(
                        en = "A river's impressive span on a flat map hides physical obstacles such as waterfalls, rapids, seasonal droughts, and frozen estuaries. The Congo River carries enormous water volume, yet cataracts near the Atlantic coast sever its interior basin from direct ocean shipping. Likewise, Siberia's mighty rivers drain north into Arctic sea ice, restricting year-round commercial access.",
                        it = "L'estensione di un fiume su una carta nasconde ostacoli fisici decisivi come cascate, rapide, siccità stagionali ed estuari ghiacciati. Il fiume Congo ha una portata immensa, ma le cateratte vicine alla costa atlantica isolano il bacino interno dalla navigazione oceanica diretta. Analogamente, i grandi fiumi siberiani sfociano nei ghiacci dell'Artico, limitando l'accesso commerciale per gran parte dell'anno.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Upstream Power, Downstream Risk",
                        it = "Potere a monte, rischio a valle",
                    ),
                    body = BilingualText(
                        en = "Transboundary river basins lock neighboring countries into permanent hydro-political interdependence. Major dams on the Nile, Tigris-Euphrates, or Mekong generate vital electricity and irrigation upstream while raising acute anxiety over reduced water flow downstream. As climate variability sharpens drought cycles, river-sharing treaties become core instruments of regional security.",
                        it = "I bacini fluviali transfrontalieri legano i Paesi vicini in un'interdipendenza idropolitica permanente. Grandi dighe sul Nilo, sul Tigri-Eufrate o sul Mekong producono elettricità e irrigazione preziose a monte, ma suscitano forti timori per la riduzione della portata a valle. Con l'intensificarsi delle siccità, gli accordi sulla gestione delle acque diventano pilastri della sicurezza regionale.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Low-cost river transport unlocks comparative advantage by letting fertile inland plains specialize and reach distant coastal markets without freight costs eating the margin.",
                it = "Il trasporto fluviale a basso costo libera il vantaggio comparato, permettendo alle pianure interne fertili di specializzarsi e raggiungere mercati costieri lontani senza che i costi logistici erodano i margini.",
            ),
            relatedLessonId = "econ_comparative",
            quoteText = BilingualText(
                en = "As by means of water-carriage a more extensive market is opened to every sort of industry than what land-carriage alone can afford it, so it is upon the sea-coast, and along the banks of navigable rivers, that industry of every kind naturally begins to subdivide and improve itself.",
                it = "Poiché tramite il trasporto per acqua si apre a ogni tipo di industria un mercato più ampio di quello che il solo trasporto terrestre può offrire, è lungo le coste marine e le rive dei fiumi navigabili che ogni industria comincia naturalmente a suddividersi e perfezionarsi.",
            ),
            quoteAuthor = "Adam Smith",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do navigable river basins accelerate regional economic development?",
                        it = "Perché i bacini fluviali navigabili accelerano lo sviluppo economico regionale?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Water transport moves bulk goods inland at far lower energy and financial cost than overland freight",
                            it = "Il trasporto su acqua sposta merci voluminose nell'entroterra a costi energetici ed economici molto inferiori a quello terrestre",
                        ),
                        BilingualText(
                            en = "Rivers automatically prevent flooding in agricultural plains",
                            it = "I fiumi impediscono automaticamente le inondazioni nelle pianure agricole",
                        ),
                        BilingualText(
                            en = "Inland barges travel faster than modern freight trains",
                            it = "Le chiatte fluviali viaggiano più velocemente dei moderni treni merci",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Low friction makes water haulage dramatically cheaper per ton, expanding market size and specialization.",
                        it = "Il basso attrito rende il trasporto su acqua nettamente più economico per tonnellata, ampliando mercati e specializzazione.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What limits the Congo River's role as an unbroken commercial artery to the Atlantic Ocean?",
                        it = "Che cosa limita il ruolo del fiume Congo come arteria commerciale ininterrotta verso l'Oceano Atlantico?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Its estuary freezes solid during winter months",
                            it = "Il suo estuario congela completamente nei mesi invernali",
                        ),
                        BilingualText(
                            en = "Rapids and cataracts near the coast block continuous ocean-to-interior navigation",
                            it = "Rapide e cateratte vicino alla costa impediscono la navigazione continua dall'oceano all'entroterra",
                        ),
                        BilingualText(
                            en = "It carries too little water volume for barges",
                            it = "Ha una portata d'acqua troppo scarsa per le chiatte",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Despite massive water volume, coastal cataracts prevent ocean vessels from sailing straight into the Congo basin.",
                        it = "Nonostante l'enorme portata, le cateratte costiere impediscono alle navi oceaniche di risalire direttamente nel bacino del Congo.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do large upstream dams frequently spark diplomatic disputes on shared rivers?",
                        it = "Perché le grandi dighe a monte innescano spesso controversie diplomatiche sui fiumi condivisi?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Dams always raise sea levels at the river mouth",
                            it = "Le dighe fanno sempre salire il livello del mare alla foce",
                        ),
                        BilingualText(
                            en = "Hydroelectric turbines consume all dissolved oxygen in the river",
                            it = "Le turbine idroelettriche consumano tutto l'ossigeno disciolto nel fiume",
                        ),
                        BilingualText(
                            en = "Downstream states fear reduced water flow, disrupted agriculture, and strategic vulnerability",
                            it = "Gli Stati a valle temono riduzioni della portata, danni all'agricoltura e vulnerabilità strategica",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Controlling reservoir filling and release gives upstream nations leverage over downstream water security.",
                        it = "Controllare il riempimento e il rilascio dei bacini conferisce ai Paesi a monte una leva sulla sicurezza idrica di chi sta a valle.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "geo_energy",
            discipline = KnowledgeDiscipline.GEOPOLITICS,
            readMinutes = 5,
            title = BilingualText(
                en = "Energy Transitions",
                it = "Transizioni energetiche",
            ),
            hook = BilingualText(
                en = "When Britain's Royal Navy converted its battleships from Welsh coal to oil just before World War I, it gained decisive speed and range—and permanently tied British grand strategy to Middle Eastern oilfields. Every primary fuel shift redraws the map of global power.",
                it = "Quando la Royal Navy britannica convertì le sue corazzate dal carbone gallese al petrolio poco prima della Prima guerra mondiale, guadagnò velocità e autonomia decisive, legando però stabilmente la strategia britannica ai giacimenti mediorientali. Ogni cambio di fonte energetica primaria ridisegna la mappa del potere globale.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Fuel Density Reshapes Power",
                        it = "La densità energetica muove il potere",
                    ),
                    body = BilingualText(
                        en = "Shifting from wood to coal powered the Industrial Revolution and elevated coal-rich regions like Britain and the Ruhr into industrial superpowers. Oil's higher energy density and liquid handling then transformed mobility, aviation, and twentieth-century geopolitics. Each dominant energy system rewards the nations controlling extraction, refining, or transit.",
                        it = "Il passaggio dal legno al carbone alimentò la Rivoluzione industriale e trasformò aree carbonifere come la Gran Bretagna e la Ruhr in potenze manifatturiere. La maggiore densità energetica e la forma liquida del petrolio rivoluzionarono poi trasporti, aviazione e geopolitica del Novecento. Ogni sistema energetico dominante premia gli Stati che controllano estrazione, raffinazione o transito.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "From Fuels to Minerals",
                        it = "Dai combustibili ai minerali",
                    ),
                    body = BilingualText(
                        en = "Renewables and electrification reduce continuous dependence on imported fossil fuels, shifting strategic competition toward manufacturing and critical minerals. Wind turbines, solar arrays, and grid batteries rely heavily on copper, lithium, cobalt, rare earths, and concentrated refining chains. Geopolitical leverage migrates from oil wells to mineral processing, grid hardware, and clean-tech supply chains.",
                        it = "Rinnovabili ed elettrificazione riducono la dipendenza continua dall'importazione di combustibili fossili, spostando la competizione verso manifattura e minerali critici. Turbine eoliche, pannelli solari e batterie di rete richiedono rame, litio, cobalto, terre rare e filiere di raffinazione altamente concentrate. La leva geopolitica migra così dai pozzi petroliferi alla lavorazione dei minerali e alle catene industriali.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Additions Before Replacements",
                        it = "Aggiunte prima che sostituzioni",
                    ),
                    body = BilingualText(
                        en = "Energy historian Vaclav Smil highlights that global transitions historically unfold across decades, not overnight. Coal did not quickly eliminate wood, nor did oil erase coal; new sources usually stack atop rising global demand before displacing incumbents. Because power plants, steel furnaces, and shipping fleets last 30 to 50 years, physical infrastructure inertia sets the real tempo of change.",
                        it = "Lo storico dell'energia Vaclav Smil evidenzia che le transizioni globali si svolgono storicamente nell'arco di decenni, non da un giorno all'altro. Il carbone non eliminò subito il legno, né il petrolio cancellò il carbone: le nuove fonti tendono a sommarsi a una domanda crescente prima di sostituire quelle precedenti. Poiché centrali, altiforni e flotte navali durano 30-50 anni, l'inerzia delle infrastrutture detta il ritmo reale del cambiamento.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Every energy transition obeys thermodynamic limits: denser energy flows enable more useful work, yet conversion losses and infrastructure lifetimes constrain how fast societies can rewire.",
                it = "Ogni transizione energetica risponde ai vincoli della termodinamica: flussi energetici più densi consentono più lavoro utile, ma le perdite di conversione e la durata degli impianti limitano la velocità con cui una società può trasformarsi.",
            ),
            relatedLessonId = "sci_entropy",
            quoteText = BilingualText(
                en = "Safety and certainty in oil lie in variety and variety alone.",
                it = "La sicurezza e la certezza nel petrolio risiedono nella varietà, e soltanto nella varietà.",
            ),
            quoteAuthor = "Winston Churchill",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How does a shift toward renewables and electrification alter geopolitical competition?",
                        it = "In che modo il passaggio a rinnovabili ed elettrificazione modifica la competizione geopolitica?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "It removes all supply-chain dependencies between countries",
                            it = "Elimina qualsiasi dipendenza dalle filiere tra Paesi",
                        ),
                        BilingualText(
                            en = "It shifts strategic focus from continuous fuel imports toward critical minerals, refining, and grid hardware",
                            it = "Sposta l'attenzione strategica dalle importazioni continue di combustibili a minerali critici, raffinazione e componenti di rete",
                        ),
                        BilingualText(
                            en = "It makes coal the primary backup fuel for electric aviation",
                            it = "Rende il carbone il combustibile principale di riserva per l'aviazione elettrica",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Clean energy reduces fuel-flow bottlenecks while creating new concentration points in mineral processing and manufacturing.",
                        it = "L'energia pulita riduce la dipendenza dai flussi continui di combustibili, ma crea nuovi snodi critici nella raffinazione mineraria e nella manifattura.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do global energy transitions historically take decades according to Vaclav Smil?",
                        it = "Perché, secondo Vaclav Smil, le transizioni energetiche globali richiedono storicamente decenni?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Existing power plants, grids, and industrial assets have multi-decade lifespans and rising total demand",
                            it = "Centrali, reti e impianti industriali esistenti hanno cicli di vita pluridecennali e la domanda totale continua a crescere",
                        ),
                        BilingualText(
                            en = "Engineers refuse to adopt new fuels until older reserves are completely exhausted",
                            it = "Gli ingegneri rifiutano di adottare nuove fonti finché le vecchie riserve non sono completamente esaurite",
                        ),
                        BilingualText(
                            en = "International law caps annual renewable installations",
                            it = "Il diritto internazionale impone un tetto annuale alle installazioni rinnovabili",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Capital-intensive energy infrastructure turns over slowly, so new sources initially add capacity rather than instantly replacing legacy fuels.",
                        it = "Le infrastrutture energetiche ad alta intensità di capitale si rinnovano lentamente, per cui le nuove fonti all'inizio si affiancano a quelle esistenti.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What strategic trade-off did Britain accept when converting the Royal Navy from coal to oil before WWI?",
                        it = "Quale compromesso strategico accettò la Gran Bretagna convertendo la Royal Navy dal carbone al petrolio prima della Prima guerra mondiale?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Slower ships in exchange for domestic fuel self-sufficiency",
                            it = "Navi più lente in cambio dell'autosufficienza energetica domestica",
                        ),
                        BilingualText(
                            en = "Lower fuel energy density in exchange for cheaper boilers",
                            it = "Minore densità energetica in cambio di caldaie più economiche",
                        ),
                        BilingualText(
                            en = "Superior naval speed and range in exchange for reliance on foreign oil supplies",
                            it = "Maggiore velocità e autonomia navale in cambio della dipendenza da forniture petrolifere estere",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Britain had abundant domestic coal but no domestic oil, trading self-sufficiency for superior naval performance.",
                        it = "La Gran Bretagna disponeva di abbondante carbone interno ma non di petrolio, scambiando l'autosufficienza con prestazioni navali superiori.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "geo_balance",
            discipline = KnowledgeDiscipline.GEOPOLITICS,
            readMinutes = 4,
            title = BilingualText(
                en = "Balance of Power",
                it = "Equilibrio di potenza",
            ),
            hook = BilingualText(
                en = "In 1815, after defeating Napoleon, Europe's monarchs did not dismember France—they restored it to the diplomatic table at the Congress of Vienna. They grasped a cold rule of statecraft: crushing one rival too thoroughly often clears the field for the next hegemon.",
                it = "Nel 1815, sconfitto Napoleone, le monarchie europee non smembrarono la Francia: la riportarono al tavolo diplomatico del Congresso di Vienna. Conoscevano una regola spietata della politica internazionale: schiacciare troppo un rivale spiana spesso la strada all'egemone successivo.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Counterweights Against Hegemony",
                        it = "Contrappesi all'egemonia",
                    ),
                    body = BilingualText(
                        en = "In an international arena lacking a world government, states fear any single power growing strong enough to dictate terms to all others. When a major power surges, neighbors typically respond by expanding their own forces—internal balancing—or forging defensive coalitions—external balancing. Order arises less from universal harmony than from mutual deterrence among rival centers of strength.",
                        it = "In un'arena internazionale priva di un governo mondiale, gli Stati temono che una sola potenza diventi abbastanza forte da imporre le proprie regole a tutti. Quando un attore cresce rapidamente, i vicini reagiscono potenziando le proprie forze — bilanciamento interno — o stringendo coalizioni difensive — bilanciamento esterno. L'ordine nasce meno dall'armonia universale che dalla deterrenza reciproca tra poli rivali.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Security Dilemma",
                        it = "Il dilemma della sicurezza",
                    ),
                    body = BilingualText(
                        en = "Steps one country takes purely for self-defense frequently look threatening to its neighbors. Expanding a fleet to guard shipping lanes or fortifying a border can trigger a counter-buildup even when neither side initially intends aggression. Misreading defensive fear as offensive ambition turns cautious balancing into volatile arms spirals.",
                        it = "Le misure adottate da uno Stato a puro scopo difensivo appaiono spesso minacciose ai vicini. Potenziare una flotta per proteggere le rotte commerciali o fortificare una frontiera può innescare un riarmo simmetrico anche se nessuna parte desidera inizialmente la guerra. Scambiare la prudenza difensiva per ambizione offensiva trasforma il bilanciamento in spirali di tensione.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Polarity and Fragility",
                        it = "Polarità e fragilità",
                    ),
                    body = BilingualText(
                        en = "International relations theorists debate whether peace holds best under unipolar, bipolar, or multipolar distributions of power. Bipolar systems like the Cold War simplify alliance math yet carry catastrophic escalation risk between two rivals. Multipolar systems allow flexible coalitions, but tangled commitments and miscalculation—as in July 1914—can pull great powers into unintended war.",
                        it = "I teorici delle relazioni internazionali discutono se la stabilità regga meglio in sistemi unipolari, bipolari o multipolari. I sistemi bipolari come la Guerra Fredda semplificano il calcolo delle alleanze, ma comportano un rischio di escalation catastrofico tra due rivali. I sistemi multipolari offrono coalizioni flessibili, ma impegni intrecciati ed errori di calcolo — come nel luglio 1914 — possono trascinare le grandi potenze in conflitti indesiderati.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "While classic balance-of-power politics relies on rival coalitions to check dominance, postwar institutions like Bretton Woods tried to channel state power inside shared economic rules.",
                it = "Mentre la politica classica dell'equilibrio di potenza si affida a coalizioni rivali per frenare il dominio, istituzioni postbelliche come Bretton Woods tentarono di incanalare la potenza statale dentro regole economiche condivise.",
            ),
            relatedLessonId = "hist_bretton",
            quoteText = BilingualText(
                en = "It was the rise of Athens and the fear that this inspired in Sparta that made war inevitable.",
                it = "Fu l'ascesa di Atene e la paura che questa ispirò a Sparta a rendere inevitabile la guerra.",
            ),
            quoteAuthor = "Thucydides",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What distinguishes external balancing from internal balancing?",
                        it = "Che cosa distingue il bilanciamento esterno dal bilanciamento interno?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "External balancing uses trade tariffs, while internal balancing uses diplomacy",
                            it = "Il bilanciamento esterno usa i dazi commerciali, mentre quello interno usa la diplomazia",
                        ),
                        BilingualText(
                            en = "External balancing applies only to naval powers",
                            it = "Il bilanciamento esterno riguarda solo le potenze navali",
                        ),
                        BilingualText(
                            en = "External balancing forms coalitions with other states, while internal balancing builds domestic strength",
                            it = "Il bilanciamento esterno forma coalizioni con altri Stati, mentre quello interno rafforza le capacità domestiche",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "States counter rising rivals either by growing their own military and economic capacity (internal) or allying with others (external).",
                        it = "Gli Stati contrastano un rivale in ascesa aumentando le proprie risorse militari ed economiche (interno) oppure alleandosi con altri (esterno).",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the core mechanism of the security dilemma?",
                        it = "Qual è il meccanismo centrale del dilemma della sicurezza?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Wealthy states refuse to fund defense budgets during peacetime",
                            it = "Gli Stati ricchi rifiutano di finanziare la difesa in tempo di pace",
                        ),
                        BilingualText(
                            en = "One state's defensive buildup makes neighbors feel less secure, prompting counter-arming",
                            it = "Il rafforzamento difensivo di uno Stato fa sentire meno sicuri i vicini, spingendoli a riarmarsi a loro volta",
                        ),
                        BilingualText(
                            en = "Alliances automatically dissolve once a treaty is signed",
                            it = "Le alleanze si sciolgono automaticamente non appena viene firmato un trattato",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Because military capability is ambiguous, purely defensive moves can be read as offensive threats and trigger an arms race.",
                        it = "Poiché le capacità militari sono ambigue, mosse puramente difensive possono essere lette come minacce offensive e innescare una corsa agli armamenti.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did the victors at the 1815 Congress of Vienna preserve France as a major European power?",
                        it = "Perché i vincitori al Congresso di Vienna del 1815 preservarono la Francia come grande potenza europea?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "To prevent any single victorious rival from dominating the continent unchecked",
                            it = "Per impedire a qualsiasi singolo rivale vincitore di dominare il continente senza contrappesi",
                        ),
                        BilingualText(
                            en = "Because France still controlled the largest army in Europe after Waterloo",
                            it = "Perché la Francia controllava ancora l'esercito più grande d'Europa dopo Waterloo",
                        ),
                        BilingualText(
                            en = "To establish a unified European parliament",
                            it = "Per istituire un parlamento europeo unificato",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Keeping France intact maintained a counterweight that prevented Russia, Prussia, or Austria from tipping into continental hegemony.",
                        it = "Mantenere intatta la Francia preservò un contrappeso capace di impedire a Russia, Prussia o Austria di raggiungere l'egemonia continentale.",
                    ),
                ),
            ),
        ),

        // =========================================================================
        // PSYCHOLOGY (5 lessons)
        // =========================================================================
        KnowledgeLesson(
            id = "psy_biases",
            discipline = KnowledgeDiscipline.PSYCHOLOGY,
            readMinutes = 4,
            title = BilingualText(
                en = "Cognitive Biases",
                it = "Bias cognitivi: ancoraggio e disponibilità",
            ),
            hook = BilingualText(
                en = "Spin a rigged wheel of fortune before asking people what share of UN members are African nations, and a higher random spin drags their guesses sharply upward. Even when people know a starting number is arbitrary, the mind clings to it like a ship to an anchor.",
                it = "Fai girare una ruota della fortuna truccata prima di chiedere quale percentuale dei membri ONU sia africana, e un numero casuale più alto trascinerà nettamente verso l'alto le stime. Anche sapendo che il numero iniziale è arbitrario, la mente vi si aggrappa come una nave all'ancora.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Anchoring Trap",
                        it = "La trappola dell'ancoraggio",
                    ),
                    body = BilingualText(
                        en = "Anchoring happens when an initial figure—a crossed-out list price, an opening salary offer, or an irrelevant cue—distorts every estimate that follows. People try to adjust away from the starting point, yet Amos Tversky and Daniel Kahneman demonstrated that adjustments are routinely insufficient. In negotiations, the first plausible number placed on the table often defines the entire bargaining corridor.",
                        it = "L'ancoraggio si verifica quando un valore iniziale — un prezzo di listino barrato, una prima offerta salariale o uno stimolo irrilevante — distorce tutte le stime successive. Le persone tentano di correggersi allontanandosi dal punto di partenza, ma Amos Tversky e Daniel Kahneman dimostrarono che l'aggiustamento è quasi sempre insufficiente. Nelle trattative, la prima cifra plausibile messa sul tavolo definisce spesso l'intero intervallo negoziale.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Availability Heuristic",
                        it = "L'euristica della disponibilità",
                    ),
                    body = BilingualText(
                        en = "Rather than computing true probabilities, the brain judges how common an event is by how easily vivid examples leap to mind. Dramatic, heavily covered hazards—like plane crashes or shark attacks—feel far likelier than statistically larger killers such as heart disease or household falls. Media salience routinely masquerades as objective risk.",
                        it = "Invece di calcolare vere probabilità, il cervello stima quanto sia frequente un evento in base alla facilità con cui richiama esempi vividi alla memoria. Pericoli drammatici e amplificati dai media — come incidenti aerei o attacchi di squali — sembrano molto più probabili di cause statisticamente ben più frequenti come malattie cardiache o cadute domestiche. La visibilità mediatica si spaccia spesso per rischio oggettivo.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Debiasing With Structure",
                        it = "Ridurre i bias con metodo",
                    ),
                    body = BilingualText(
                        en = "Simply knowing a bias exists rarely neutralizes it in real time because intuition operates below conscious awareness. Reliable defenses depend on external procedures: write down an independent valuation before seeing an asking price, check base-rate statistics before judging risk, and actively hunt for quiet counterexamples. Structured checklists beat willpower when shortcuts misfire.",
                        it = "Sapere semplicemente che un bias esiste raramente basta a neutralizzarlo sul momento, perché l'intuizione opera sotto la soglia della coscienza. Le difese efficaci si basano su procedure esterne: scrivere una valutazione indipendente prima di leggere il prezzo richiesto, verificare i tassi di base statistici prima di stimare un rischio e cercare attivamente controesempi silenziosi. Le checklist strutturate battono la forza di volontà quando le scorciatoie falliscono.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Anchoring and availability emerge directly from dual-process cognition: fast mental shortcuts answer hard probability questions before slow analysis ever checks the data.",
                it = "Ancoraggio e disponibilità nascono direttamente dal pensiero a doppio processo: scorciatoie mentali rapide rispondono a domande probabilistiche difficili prima che l'analisi lenta controlli i dati.",
            ),
            relatedLessonId = "psy_systems",
            quoteText = BilingualText(
                en = "In general, these heuristics are quite useful, but sometimes they lead to severe and systematic errors.",
                it = "In generale, queste euristiche sono piuttosto utili, ma talvolta conducono a errori gravi e sistematici.",
            ),
            quoteAuthor = "Amos Tversky & Daniel Kahneman",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why does a crossed-out \"original price\" next to a sale tag increase willingness to pay?",
                        it = "Perché un \"prezzo originale\" barrato accanto al prezzo scontato aumenta la disponibilità a pagare?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "It proves the product was manufactured recently",
                            it = "Dimostra che il prodotto è stato fabbricato di recente",
                        ),
                        BilingualText(
                            en = "It sets a high mental anchor that makes the discounted price feel like a bargain",
                            it = "Fissa un'ancora mentale alta che fa percepire il prezzo scontato come un affare",
                        ),
                        BilingualText(
                            en = "It triggers the availability heuristic through statistical base rates",
                            it = "Attiva l'euristica della disponibilità attraverso i tassi statistici di base",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "The higher reference price anchors your sense of value, so the sale price feels cheaper by comparison even if it is still overpriced.",
                        it = "Il prezzo di riferimento più alto ancora la percezione del valore, facendo apparire conveniente lo sconto anche se il bene resta caro.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "After watching weeks of news coverage about a rare aviation accident, a traveler decides to drive 900 kilometers instead of flying. Which bias is primarily at work?",
                        it = "Dopo settimane di telegiornali su un raro incidente aereo, un viaggiatore decide di guidare per 900 chilometri invece di volare. Quale bias è principalmente all'opera?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Anchoring bias",
                            it = "Bias di ancoraggio",
                        ),
                        BilingualText(
                            en = "Dunning-Kruger effect",
                            it = "Effetto Dunning-Kruger",
                        ),
                        BilingualText(
                            en = "Availability heuristic",
                            it = "Euristica della disponibilità",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Vivid, easily recalled footage makes flying feel riskier than driving despite much higher statistical fatality rates on highways.",
                        it = "Immagini vivide e facili da ricordare fanno percepire il volo più rischioso della guida, nonostante i tassi statistici stradali siano ben più alti.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which strategy best counters anchoring before entering a negotiation?",
                        it = "Quale strategia contrasta meglio l'ancoraggio prima di iniziare una trattativa?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Calculate your own evidence-based target range before hearing the other side's opening figure",
                            it = "Calcolare un proprio intervallo basato su dati prima di ascoltare la cifra iniziale della controparte",
                        ),
                        BilingualText(
                            en = "Remind yourself silently to ignore the first number after you hear it",
                            it = "Ripetersi mentalmente di ignorare il primo numero dopo averlo ascoltato",
                        ),
                        BilingualText(
                            en = "Speed up the negotiation so intuition dominates",
                            it = "Velocizzare la trattativa affinché prevalga l'intuizione",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Committing to an independent benchmark beforehand anchors your reasoning in objective data rather than your counterpart's framing.",
                        it = "Definire prima un riferimento indipendente ancora il ragionamento a dati oggettivi invece che alla cornice imposta dalla controparte.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "psy_systems",
            discipline = KnowledgeDiscipline.PSYCHOLOGY,
            readMinutes = 4,
            title = BilingualText(
                en = "System 1 & System 2",
                it = "Sistema 1 e Sistema 2",
            ),
            hook = BilingualText(
                en = "A bat and a ball cost one dollar and ten cents together; the bat costs one dollar more than the ball. Almost everyone's gut instantly shouts \"ten cents\"—and almost everyone gets it wrong.",
                it = "Una mazza e una palla costano insieme un euro e dieci centesimi; la mazza costa un euro più della palla. L'istinto di quasi tutti risponde subito \"dieci centesimi\", e quasi tutti sbagliano.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Fast Intuition, Slow Scrutiny",
                        it = "Intuizione rapida, analisi lenta",
                    ),
                    body = BilingualText(
                        en = "Dual-process psychology, popularized by Daniel Kahneman, divides mental activity into two modes rather than two physical brain organs. System 1 operates automatically, effortlessly, and instantaneously—reading facial emotion, steering a bike, or blurting out \"ten cents.\" System 2 allocates deliberate attention to effortful work like auditing an argument or checking the math (the ball actually costs five cents).",
                        it = "La psicologia del doppio processo, resa celebre da Daniel Kahneman, descrive l'attività mentale in due modalità operative, non due organi fisici separati. Il Sistema 1 agisce in modo automatico, istantaneo e senza sforzo: legge un'espressione facciale, guida una bici o spara subito \"dieci centesimi\". Il Sistema 2 dedica attenzione deliberata a compiti faticosi come verificare un ragionamento o rifare i conti (la palla costa in realtà cinque centesimi).",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Effortful Control Is Lazy",
                        it = "Il controllo analitico è pigro",
                    ),
                    body = BilingualText(
                        en = "Deliberate thinking is mentally costly and cannot supervise every micro-choice of daily life. System 2 therefore functions mostly as a reluctant editor, rubber-stamping System 1's fluent suggestions unless friction sounds an alarm. Under fatigue, distraction, or time pressure, that editorial check weakens further and snap impressions steer judgment.",
                        it = "Il pensiero deliberato è costoso sul piano mentale e non può sorvegliare ogni micro-scelta quotidiana. Il Sistema 2 agisce quindi soprattutto come un revisore riluttante, che approva i suggerimenti fluidi del Sistema 1 finché qualcosa non fa scattare un allarme. Sotto stanchezza, distrazione o fretta, questo controllo si indebolisce ulteriormente e le impressioni rapide prendono il comando.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "When Intuition Earns Trust",
                        it = "Quando fidarsi dell'intuizione",
                    ),
                    body = BilingualText(
                        en = "System 1 is not the enemy of intelligence; genuine expert intuition is compressed pattern recognition built through years of reliable feedback. A seasoned firefighter sensing an imminent roof collapse or a chess master spotting a fork relies on well-calibrated fast cues. Danger arises when we trust gut certainty in noisy, irregular environments—like short-term market forecasting—where true feedback is scarce.",
                        it = "Il Sistema 1 non è nemico dell'intelligenza: l'autentica intuizione esperta è riconoscimento di schemi compresso da anni di feedback affidabile. Un vigile del fuoco esperto che avverte il cedimento imminente di un tetto o un maestro di scacchi che coglie una forchetta si affidano a segnali rapidi ben calibrati. Il pericolo nasce quando ci fidiamo dell'istinto in ambienti rumorosi e irregolari, dove un feedback pulito non esiste.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Socratic questioning serves as a deliberate tripwire for System 2, forcing smooth intuitive assumptions out into the open for logical examination.",
                it = "Il metodo socratico funziona come un interruttore intenzionale per il Sistema 2, costringendo le assunzioni intuitive troppo fluide a esporsi alla verifica logica.",
            ),
            relatedLessonId = "phil_socratic",
            quoteText = BilingualText(
                en = "Nothing in life is as important as you think it is, while you are thinking about it.",
                it = "Nulla nella vita è importante quanto pensi che sia, nel momento stesso in cui ci stai pensando.",
            ),
            quoteAuthor = "Daniel Kahneman",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In the bat-and-ball puzzle, why do so many intelligent people initially answer ten cents?",
                        it = "Nell'indovinello della mazza e della palla, perché tante persone intelligenti rispondono d'istinto dieci centesimi?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "System 1 supplies an effortless, plausible-sounding split and System 2 fails to double-check it",
                            it = "Il Sistema 1 propone una divisione immediata e plausibile e il Sistema 2 non si ferma a verificarla",
                        ),
                        BilingualText(
                            en = "Most adults have forgotten basic subtraction",
                            it = "La maggior parte degli adulti ha dimenticato le sottrazioni elementari",
                        ),
                        BilingualText(
                            en = "System 2 intentionally prefers wrong answers under stress",
                            it = "Il Sistema 2 preferisce intenzionalmente risposte errate sotto stress",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "The intuitive answer feels fluent, so the lazy analytical monitor endorses it without checking that 1.00 minus 0.10 is 0.90, not 1.00.",
                        it = "La risposta intuitiva appare fluida, per cui il controllo analitico pigro la convalida senza verificare che la differenza sarebbe 0,90 e non 1,00.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Under what conditions is fast expert intuition (System 1) most reliable?",
                        it = "In quali condizioni l'intuizione rapida esperta (Sistema 1) è più affidabile?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Whenever a decision carries high emotional stakes",
                            it = "Ogni volta che una decisione ha un'alta posta emotiva",
                        ),
                        BilingualText(
                            en = "When predicting rare, chaotic events with no repeatable pattern",
                            it = "Quando si prevedono eventi rari e caotici senza schemi ripetibili",
                        ),
                        BilingualText(
                            en = "In regular environments where repeated practice has provided fast, accurate feedback",
                            it = "In ambienti regolari in cui la pratica ripetuta ha fornito feedback rapido e accurato",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Skilled intuition requires stable cues and consistent feedback, as in chess, firefighting, or clinical triage.",
                        it = "L'intuizione competente richiede segnali stabili e feedback coerente, come negli scacchi, nei soccorsi o nella pratica clinica.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What happens to System 2 oversight when a person is exhausted or juggling multiple mental tasks?",
                        it = "Che cosa succede alla vigilanza del Sistema 2 quando una persona è esausta o gestisce più compiti mentali insieme?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Analytical scrutiny becomes sharper to compensate for fatigue",
                            it = "Il controllo analitico diventa più acuto per compensare la stanchezza",
                        ),
                        BilingualText(
                            en = "Deliberate monitoring weakens, leaving snap System 1 impulses less checked",
                            it = "Il monitoraggio deliberato si indebolisce, lasciando meno controllati gli impulsi rapidi del Sistema 1",
                        ),
                        BilingualText(
                            en = "System 1 shuts down completely until sleep resumes",
                            it = "Il Sistema 1 si spegne completamente finché non si dorme",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Cognitive load and fatigue drain deliberate attention, making impulsive or biased judgments more likely.",
                        it = "Carico cognitivo e fatica riducono l'attenzione deliberata, rendendo più probabili giudizi impulsivi o distorti.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "psy_habits",
            discipline = KnowledgeDiscipline.PSYCHOLOGY,
            readMinutes = 4,
            title = BilingualText(
                en = "Habit Loops",
                it = "Il ciclo delle abitudini",
            ),
            hook = BilingualText(
                en = "You can reverse out of your driveway while planning dinner and scarcely remember turning the wheel. Studies of daily behavior show roughly two-fifths of our actions are not active choices at all—they are automated scripts triggered by context.",
                it = "Puoi fare retromarcia fuori dal garage mentre pensi alla cena e non ricordare quasi nessun movimento del volante. Gli studi sul comportamento quotidiano mostrano che circa due quinti delle nostre azioni non sono scelte attive, ma copioni automatici innescati dal contesto.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Cue, Routine, Reward",
                        it = "Segnale, routine, ricompensa",
                    ),
                    body = BilingualText(
                        en = "Neuroscience shows that habits consolidate in the basal ganglia as a three-step loop: a cue triggers a practiced routine, which delivers a reward. Once a loop is learned, dopamine signaling shifts earlier—from the reward itself to the cue—creating anticipation before the action even starts. That chunking frees conscious attention for unfamiliar challenges.",
                        it = "Le neuroscienze mostrano che le abitudini si consolidano nei gangli della base come un ciclo in tre fasi: un segnale innesca una routine appresa, che produce una ricompensa. Quando il ciclo è consolidato, il picco di dopamina si sposta in anticipo dalla ricompensa al segnale, generando desiderio prima ancora di iniziare l'azione. Questo automatismo libera attenzione cosciente per i problemi nuovi.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Context Beats Willpower",
                        it = "Il contesto batte la volontà",
                    ),
                    body = BilingualText(
                        en = "Because cues live in places, times of day, and emotional states, resisting an old habit through pure grit usually crumbles under stress. Psychologist Wendy Wood found that people who appear most self-disciplined rarely wrestle temptation all day; they design low-friction environments instead. Moving a phone to another room or setting running shoes by the door alters behavior more reliably than pep talks.",
                        it = "Poiché i segnali risiedono nei luoghi, negli orari e negli stati emotivi, resistere a una vecchia abitudine con la sola forza di volontà crolla quasi sempre sotto stress. La psicologa Wendy Wood ha mostrato che chi appare più disciplinato raramente combatte tentazioni tutto il giorno: progetta invece ambienti a basso attrito. Spostare il telefono in un'altra stanza o lasciare le scarpe da corsa vicino alla porta cambia il comportamento più della motivazione.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Rewrite Rather Than Erase",
                        it = "Sostituire invece di cancellare",
                    ),
                    body = BilingualText(
                        en = "Entrenched habit circuits seldom vanish completely; they remain dormant and reactivate when familiar cues return. Lasting change usually preserves the original cue and underlying need—such as an afternoon energy lift or stress relief—while substituting a healthier routine. Shrinking the initial step lowers friction until repetition locks the new loop in place.",
                        it = "I circuiti delle abitudini radicate raramente scompaiono del tutto: restano latenti e si riattivano quando tornano i segnali familiari. Il cambiamento duraturo mantiene spesso il segnale originario e il bisogno sottostante — come una pausa pomeridiana o uno sfogo dallo stress — sostituendo però la routine con una più sana. Ridurre lo sforzo del primo passo abbassa l'attrito finché la ripetizione non consolida il nuovo ciclo.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Repetition physically reinforces synaptic circuits through neuroplasticity, converting effortful choices into low-energy neural highways over time.",
                it = "La ripetizione rafforza fisicamente i circuiti sinaptici tramite la neuroplasticità, trasformando scelte inizialmente faticose in autostrade neurali a basso consumo energetico.",
            ),
            relatedLessonId = "sci_neuroplasticity",
            quoteText = BilingualText(
                en = "Habit is thus the enormous fly-wheel of society, its most precious conservative agent.",
                it = "L'abitudine è dunque l'enorme volano della società, il suo più prezioso agente conservatore.",
            ),
            quoteAuthor = "William James",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In a well-established habit loop, when does the key dopamine surge shift?",
                        it = "In un ciclo dell'abitudine ben consolidato, dove si sposta il principale picco di dopamina?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "It disappears altogether once a habit is learned",
                            it = "Scompare del tutto una volta appresa l'abitudine",
                        ),
                        BilingualText(
                            en = "From receiving the reward to encountering the triggering cue",
                            it = "Dal momento della ricompensa al momento in cui compare il segnale scatenante",
                        ),
                        BilingualText(
                            en = "To several hours after the routine ends",
                            it = "A diverse ore di distanza dalla fine della routine",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Anticipatory dopamine fires at the cue itself, generating the urge that pulls you into the automatic routine.",
                        it = "La dopamina anticipatoria si attiva già al segnale, generando la spinta che avvia la routine automatica.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "According to Wendy Wood's research, how do highly consistent people maintain good habits?",
                        it = "Secondo le ricerche di Wendy Wood, come fanno le persone molto costanti a mantenere buone abitudini?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "They structure their surroundings to reduce friction for good actions and hide cues for bad ones",
                            it = "Strutturano l'ambiente per ridurre l'attrito delle azioni positive e nascondere i segnali di quelle negative",
                        ),
                        BilingualText(
                            en = "They rely on intense willpower to defeat constant daily cravings",
                            it = "Si affidano a una forza di volontà intensa per sconfiggere tentazioni continue",
                        ),
                        BilingualText(
                            en = "They change their routine randomly every week to avoid automation",
                            it = "Cambiano routine a caso ogni settimana per evitare l'automatismo",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Environment design harnesses automaticity instead of exhausting limited conscious self-control.",
                        it = "Progettare l'ambiente sfrutta gli automatismi anziché esaurire il limitato autocontrollo cosciente.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why is replacing a routine often more effective than trying to abolish a habit completely?",
                        it = "Perché sostituire una routine è spesso più efficace del tentare di abolire del tutto un'abitudine?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Because old cues never reappear once you decide to quit",
                            it = "Perché i vecchi segnali non ricompaiono mai una volta deciso di smettere",
                        ),
                        BilingualText(
                            en = "Because the basal ganglia cannot form new routines in adulthood",
                            it = "Perché i gangli della base non possono formare nuove routine in età adulta",
                        ),
                        BilingualText(
                            en = "Because the cue and craving remain active, so redirecting them into a better routine satisfies the loop",
                            it = "Perché il segnale e il bisogno restano attivi, quindi incanalarli in una routine migliore soddisfa il ciclo",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Keeping the cue and addressing the underlying reward with a healthier behavior works with existing neural wiring rather than against it.",
                        it = "Mantenere il segnale e soddisfare il bisogno sottostante con un comportamento più sano lavora a favore dei circuiti esistenti invece che contro di essi.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "psy_dunning",
            discipline = KnowledgeDiscipline.PSYCHOLOGY,
            readMinutes = 4,
            title = BilingualText(
                en = "Dunning-Kruger Effect",
                it = "Effetto Dunning-Kruger",
            ),
            hook = BilingualText(
                en = "In 1999, psychologists David Dunning and Justin Kruger tested undergraduates on logic, grammar, and humor—and found that those scoring in the bottom quarter estimated themselves above the 60th percentile. The weakest performers were not simply wrong; they lacked the yardstick needed to see how wrong they were.",
                it = "Nel 1999 gli psicologi David Dunning e Justin Kruger sottoposero alcuni studenti a test di logica, grammatica e umorismo, scoprendo che chi si collocava nell'ultimo quartile stimava la propria prestazione oltre il 60° percentile. I meno competenti non commettevano soltanto errori: mancavano proprio del metro necessario per accorgersene.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Double Burden",
                        it = "Il doppio peso dell'incompetenza",
                    ),
                    body = BilingualText(
                        en = "The knowledge required to produce a skilled answer is largely the same knowledge required to recognize a skilled answer. A beginner writing brittle code or misreading a clinical study cannot easily detect the hidden flaws in their own reasoning. Low competence therefore imposes a double burden: making errors while remaining blind to them.",
                        it = "Le competenze necessarie per produrre una risposta corretta coincidono in larga misura con quelle necessarie per valutarne la qualità. Un principiante che scrive codice fragile o legge male uno studio clinico fatica a individuare le falle del proprio ragionamento. La scarsa competenza impone dunque un doppio peso: commettere errori e non riuscire a vederli.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Beyond the Internet Meme",
                        it = "Oltre il grafico virale",
                    ),
                    body = BilingualText(
                        en = "Viral diagrams often show novices as more confident than masters—the famous \"Mount Stupid\"—yet the original 1999 data showed something subtler. Top performers still rated themselves higher than bottom performers did; the sharpest distortion was calibration error, with novices severely overestimating themselves while experts modestly underestimated how rare their mastery was. Experts often fall into a reverse blind spot, assuming what feels easy to them is easy for everyone.",
                        it = "Molti grafici virali ritraggono i principianti più sicuri degli esperti — il celebre \"Monte della Stupidità\" — ma i dati originali del 1999 mostravano un fenomeno più sottile. I migliori si valutavano comunque più in alto dei peggiori; la vera distorsione era l'errore di calibrazione: i novizi si sopravvalutavano enormemente, mentre gli esperti sottostimavano quanto fosse rara la propria abilità. Chi padroneggia un campo cade spesso nel bias opposto, credendo che ciò che gli riesce facile sia facile per tutti.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Skill Builds Calibration",
                        it = "La competenza affina il giudizio",
                    ),
                    body = BilingualText(
                        en = "Crucially, Dunning and Kruger found that brief training in logic caused weak performers to lower their self-ratings—because new skill handed them a mirror to see earlier mistakes. Blind peer critique, prediction logs, and objective benchmarks puncture overconfidence far better than vague self-doubt. Genuine epistemic humility grows from measuring reality, not merely doubting yourself.",
                        it = "Dato cruciale, Dunning e Kruger scoprirono che un breve addestramento in logica portava i partecipanti meno preparati ad abbassare la propria autovalutazione, perché la nuova competenza offriva loro lo specchio per riconoscere gli errori passati. Revisioni tra pari, diari delle previsioni e metriche oggettive correggono l'eccesso di sicurezza molto meglio del dubbio generico. La vera umiltà intellettuale nasce dal confronto con la realtà, non dalla semplice insicurezza.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Unreliable narrators in literature often dramatize the Dunning-Kruger blind spot, confidently defending choices whose flaws every attentive reader can see.",
                it = "I narratori inaffidabili della letteratura mettono spesso in scena il punto cieco di Dunning-Kruger, difendendo con sicurezza scelte di cui ogni lettore attento coglie le falle.",
            ),
            relatedLessonId = "lit_narrator",
            quoteText = BilingualText(
                en = "Ignorance more frequently begets confidence than does knowledge.",
                it = "L'ignoranza genera fiducia più spesso di quanto non faccia la conoscenza.",
            ),
            quoteAuthor = "Charles Darwin",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the \"double burden\" described by Dunning and Kruger?",
                        it = "Che cos'è il \"doppio peso\" descritto da Dunning e Kruger?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Experts work twice as hard yet earn less recognition than novices",
                            it = "Gli esperti lavorano il doppio ma ricevono meno riconoscimento dei principianti",
                        ),
                        BilingualText(
                            en = "People must study both theory and history to pass logic tests",
                            it = "Bisogna studiare sia teoria sia storia per superare i test di logica",
                        ),
                        BilingualText(
                            en = "Low skill both causes mistakes and deprives a person of the metacognitive skill to recognize them",
                            it = "La scarsa competenza provoca errori e al tempo stesso priva della capacità metacognitiva di riconoscerli",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Evaluating performance draws on the same domain competence required to perform well in the first place.",
                        it = "Valutare una prestazione richiede la stessa competenza disciplinare necessaria per eseguirla bene.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What did the original 1999 Dunning-Kruger data actually show about top performers?",
                        it = "Che cosa mostravano realmente i dati originali di Dunning e Kruger del 1999 sui partecipanti migliori?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "They rated themselves higher than novices did, yet slightly underestimated their relative standing compared to peers",
                            it = "Si valutavano più in alto dei principianti, ma sottostimavano leggermente il proprio vantaggio relativo rispetto agli altri",
                        ),
                        BilingualText(
                            en = "They rated themselves lower in absolute terms than bottom-quartile performers",
                            it = "Si assegnavano punteggi assoluti più bassi rispetto ai partecipanti dell'ultimo quartile",
                        ),
                        BilingualText(
                            en = "They estimated their scores with zero error",
                            it = "Stimavano i propri punteggi senza alcun margine di errore",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Experts had higher absolute confidence than novices, but tended to assume peers found the tasks equally manageable.",
                        it = "Gli esperti avevano una fiducia assoluta più alta dei novizi, ma tendevano a presumere che anche gli altri trovassero i compiti gestibili.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What happened when low-scoring participants received brief training in logical reasoning?",
                        it = "Che cosa accadde quando i partecipanti con punteggi bassi ricevettero un breve addestramento di logica?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Their overconfidence increased even further",
                            it = "Il loro eccesso di sicurezza aumentò ancora di più",
                        ),
                        BilingualText(
                            en = "Their self-assessments became more accurate as they recognized prior errors",
                            it = "Le loro autovalutazioni divennero più accurate perché riuscirono a vedere gli errori precedenti",
                        ),
                        BilingualText(
                            en = "They refused to estimate their performance at all",
                            it = "Rifiutarono del tutto di stimare la propria prestazione",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Gaining real competence improved metacognition, allowing participants to spot gaps they had previously missed.",
                        it = "Acquisire competenza reale migliorò la metacognizione, consentendo ai partecipanti di vedere lacune prima invisibili.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "psy_flow",
            discipline = KnowledgeDiscipline.PSYCHOLOGY,
            readMinutes = 4,
            title = BilingualText(
                en = "Flow State",
                it = "Stato di flusso",
            ),
            hook = BilingualText(
                en = "Halfway up a sheer granite face or deep inside a violin cadenza, self-consciousness vanishes and two hours dissolve like ten minutes. Psychologist Mihaly Csikszentmihalyi interviewed surgeons, musicians, and climbers worldwide and found them describing the exact same peak state.",
                it = "A metà di una parete di granito o immersi nella cadenza di un violino, l'autocoscienza svanisce e due ore si sciolgono come dieci minuti. Lo psicologo Mihaly Csikszentmihalyi intervistò chirurghi, musicisti e alpinisti in tutto il mondo, scoprendo che descrivevano tutti esattamente lo stesso stato ottimale.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "The Challenge-Skill Channel",
                        it = "Il canale sfida-abilità",
                    ),
                    body = BilingualText(
                        en = "Flow arises when a task's difficulty sits just above your current capability, demanding full focus without tipping into panic. When challenge far outstrips skill, anxiety takes over; when skill far outstrips challenge, boredom creeps in. Working inside this narrow corridor stretches ability and steadily pushes mastery upward.",
                        it = "Il flusso nasce quando la difficoltà di un compito supera appena le tue capacità attuali, richiedendo attenzione totale senza scivolare nel panico. Se la sfida supera di molto l'abilità subentra l'ansia; se l'abilità supera di molto la sfida arriva la noia. Operare dentro questo stretto corridoio espande le capacità e fa crescere progressivamente la padronanza.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Conditions for Absorption",
                        it = "Condizioni dell'assorbimento",
                    ),
                    body = BilingualText(
                        en = "Three structural ingredients reliably invite flow: clear moment-to-moment goals, immediate unambiguous feedback, and unbroken concentration. Once they align, working memory fills completely with the task, quieting the brain's anxious self-commentary. Action and awareness fuse so cleanly that demanding work feels oddly effortless.",
                        it = "Tre ingredienti strutturali favoriscono con regolarità il flusso: obiettivi chiari momento per momento, feedback immediato e inequivocabile, e concentrazione ininterrotta. Quando si allineano, la memoria di lavoro si riempie interamente del compito, zittendo il commento interiore ansioso. Azione e consapevolezza si fondono così bene che uno sforzo intenso appare sorprendentemente fluido.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "The Leisure Paradox",
                        it = "Il paradosso del tempo libero",
                    ),
                    body = BilingualText(
                        en = "Csikszentmihalyi's real-time sampling studies uncovered a surprising paradox: people experience flow far more often during structured work or active hobbies than while passively watching television. Endless scrolling offers zero friction and instant novelty, yet fragments attention instead of focusing it. Deep fulfillment usually comes from chosen effort with clear stakes, not from the absence of effort.",
                        it = "Gli studi di campionamento in tempo reale di Csikszentmihalyi rivelarono un paradosso sorprendente: le persone entrano in flusso molto più spesso durante lavori strutturati o hobby attivi che guardando passivamente la televisione. Lo scorrimento infinito offre attrito zero e novità istantanea, ma frammenta l'attenzione invece di concentrarla. La soddisfazione profonda nasce di solito da uno sforzo scelto con posta chiara, non dall'assenza di sforzo.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Scheduling distraction-free blocks during your natural circadian peak of alertness makes entering flow far more reliable than forcing deep focus during biological troughs.",
                it = "Collocare blocchi privi di distrazioni durante il picco circadiano naturale di vigilanza rende l'ingresso nel flusso molto più affidabile che forzare la concentrazione nei cali biologici.",
            ),
            relatedLessonId = "sci_circadian",
            quoteText = BilingualText(
                en = "The best moments usually occur when a person's body or mind is stretched to its limits in a voluntary effort to accomplish something difficult and worthwhile.",
                it = "I momenti migliori si verificano di solito quando il corpo o la mente di una persona sono spinti al limite in uno sforzo volontario per compiere qualcosa di difficile e degno di valore.",
            ),
            quoteAuthor = "Mihaly Csikszentmihalyi",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What balance between task difficulty and personal skill produces flow?",
                        it = "Quale equilibrio tra difficoltà del compito e abilità personale genera lo stato di flusso?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "High challenge closely matched to—or slightly above—high skill",
                            it = "Sfida elevata ben bilanciata o leggermente superiore a un'abilità elevata",
                        ),
                        BilingualText(
                            en = "Zero challenge paired with high skill so the mind can drift",
                            it = "Sfida nulla abbinata a grande abilità così da lasciare vagare la mente",
                        ),
                        BilingualText(
                            en = "Extreme challenge paired with beginner skill",
                            it = "Sfida estrema abbinata a competenze da principiante",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Flow sits between boredom and anxiety, where difficulty stretches skill without overwhelming it.",
                        it = "Il flusso si colloca tra noia e ansia, nel punto in cui la difficoltà mette alla prova l'abilità senza schiacciarla.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which trio of conditions most reliably supports entering flow?",
                        it = "Quale combinazione di condizioni favorisce più affidabilmente l'ingresso nel flusso?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Vague goals, frequent multitasking, and delayed evaluation",
                            it = "Obiettivi vaghi, multitasking frequente e valutazione ritardata",
                        ),
                        BilingualText(
                            en = "Clear immediate goals, direct feedback, and uninterrupted attention",
                            it = "Obiettivi immediati chiari, feedback diretto e attenzione ininterrotta",
                        ),
                        BilingualText(
                            en = "Passive entertainment, low stakes, and constant notifications",
                            it = "Intrattenimento passivo, posta bassa e notifiche continue",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Clear targets and instant feedback keep attention locked on the task without leaving mental bandwidth for distraction.",
                        it = "Obiettivi chiari e feedback immediato tengono l'attenzione agganciata al compito senza lasciare spazio mentale alle distrazioni.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why did Csikszentmihalyi's studies find more flow at work than during passive TV watching?",
                        it = "Perché gli studi di Csikszentmihalyi rilevarono più stato di flusso sul lavoro che davanti alla TV?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Because work never involves stress or deadlines",
                            it = "Perché il lavoro non comporta mai stress o scadenze",
                        ),
                        BilingualText(
                            en = "Because television programs are too intellectually demanding",
                            it = "Perché i programmi televisivi sono troppo impegnativi sul piano intellettuale",
                        ),
                        BilingualText(
                            en = "Because structured work more often supplies clear goals, feedback, and active skill engagement",
                            it = "Perché il lavoro strutturato offre più spesso obiettivi chiari, feedback e impiego attivo delle abilità",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Passive consumption demands little skill and delivers no mastery feedback, rarely triggering deep absorption.",
                        it = "Il consumo passivo richiede poche abilità e non offre feedback di padronanza, innescando raramente un assorbimento profondo.",
                    ),
                ),
            ),
        ),

        // =========================================================================
        // LITERATURE (5 lessons)
        // =========================================================================
        KnowledgeLesson(
            id = "lit_hero",
            discipline = KnowledgeDiscipline.LITERATURE,
            readMinutes = 4,
            title = BilingualText(
                en = "Hero's Journey",
                it = "Il viaggio dell'eroe",
            ),
            hook = BilingualText(
                en = "From Homer's Odyssey and the ancient Epic of Gilgamesh to Star Wars and Spirited Away, stories separated by oceans and millennia keep retracing the same underlying skeleton. Why do audiences recognize a stranger's journey before the second act even begins?",
                it = "Dall'Odissea di Omero e dall'antico Poema di Gilgamesh fino a Star Wars e La città incantata, storie separate da oceani e millenni ripercorrono lo stesso scheletro narrativo. Perché il pubblico riconosce il cammino di uno sconosciuto prima ancora che inizi il secondo atto?",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Departure, Initiation, Return",
                        it = "Partenza, iniziazione, ritorno",
                    ),
                    body = BilingualText(
                        en = "In The Hero with a Thousand Faces (1949), comparative mythologist Joseph Campbell distilled hundreds of world myths into a three-part pattern he called the monomyth. First comes Departure, when a call to adventure pulls the protagonist from the ordinary world across a threshold. Next comes Initiation—trials, allies, and a central ordeal—followed by Return, carrying hard-won insight back to the community.",
                        it = "Ne L'eroe dai mille volti (1949), il mitologo comparato Joseph Campbell distillò centinaia di miti del mondo in uno schema in tre fasi chiamato monomito. Prima viene la Partenza, quando una chiamata all'avventura strappa il protagonista al mondo ordinario oltre una soglia. Seguono l'Iniziazione — prove, alleati e una crisi centrale — e il Ritorno, riportando alla comunità una saggezza conquistata a caro prezzo.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Transformation Over Triumph",
                        it = "Trasformazione prima del trionfo",
                    ),
                    body = BilingualText(
                        en = "The emotional engine of the arc is not merely defeating a villain or winning treasure, but inner transformation under pressure. Confronting the ordeal forces the protagonist to abandon an outdated identity, illusion, or fear. Without that internal shift, bringing home the prize rings hollow—the line separating enduring drama from disposable spectacle.",
                        it = "Il motore emotivo dell'arco narrativo non è soltanto sconfiggere un nemico o conquistare un tesoro, ma la trasformazione interiore sotto pressione. Affrontare la prova suprema costringe il protagonista ad abbandonare un'identità, un'illusione o una paura superata. Senza questo mutamento interno, tornare a casa con il premio suona vuoto: è ciò che distingue il dramma duraturo dal puro spettacolo.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Lens Rather Than Formula",
                        it = "Lente, non formula rigida",
                    ),
                    body = BilingualText(
                        en = "Screenwriting consultant Christopher Vogler later condensed Campbell into a twelve-stage studio blueprint, turning the monomyth into modern cinema's favorite scaffolding. Folklorists rightly caution that treating it as universal law flattens culturally distinct myths into predictable checklists. Used as a diagnostic lens rather than a mechanical recipe, however, the arc clarifies how narrative mirrors human rites of passage.",
                        it = "Lo sceneggiatore Christopher Vogler condensò in seguito Campbell in un modello in dodici tappe per gli studios, trasformando il monomito nell'impalcatura preferita del cinema moderno. Gli studiosi di folklore avvertono giustamente che trattarlo come legge universale appiattisce miti culturalmente diversi in schemi prevedibili. Usato come lente diagnostica anziché come ricetta meccanica, tuttavia, l'arco chiarisce come la narrativa rispecchi i riti di passaggio umani.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Like the challenge-skill channel in flow, a compelling heroic arc escalates trials step by step so every threshold stretches capability beyond old limits.",
                it = "Come il canale sfida-abilità nello stato di flusso, un arco eroico riuscito fa crescere le prove gradualmente affinché ogni soglia spinga le capacità oltre i vecchi limiti.",
            ),
            relatedLessonId = "psy_flow",
            quoteText = BilingualText(
                en = "A hero ventures forth from the world of common day into a region of supernatural wonder: fabulous forces are there encountered and a decisive victory is won.",
                it = "Un eroe si avventura fuori dal mondo quotidiano verso una regione di meraviglia soprannaturale: lì affronta forze favolose e ottiene una vittoria decisiva.",
            ),
            quoteAuthor = "Joseph Campbell",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What are the three overarching phases of Joseph Campbell's monomyth?",
                        it = "Quali sono le tre grandi fasi del monomito di Joseph Campbell?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Exposition, dialogue, and epilogue",
                            it = "Esposizione, dialogo ed epilogo",
                        ),
                        BilingualText(
                            en = "Departure, initiation, and return",
                            it = "Partenza, iniziazione e ritorno",
                        ),
                        BilingualText(
                            en = "Ambition, betrayal, and exile",
                            it = "Ambizione, tradimento ed esilio",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Campbell organized the heroic cycle around leaving the familiar world, enduring transformative trials, and returning changed.",
                        it = "Campbell strutturò il ciclo eroico intorno all'uscita dal mondo familiare, alle prove trasformative e al ritorno rinnovato.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What gives the final \"Return\" phase genuine dramatic resonance?",
                        it = "Che cosa conferisce alla fase finale del \"Ritorno\" una reale risonanza drammatica?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "The protagonist returns completely unchanged by the ordeal",
                            it = "Il protagonista ritorna del tutto immutato dopo la prova",
                        ),
                        BilingualText(
                            en = "The story introduces an unrelated set of new characters",
                            it = "La storia introduce un gruppo slegato di nuovi personaggi",
                        ),
                        BilingualText(
                            en = "The protagonist has undergone inner transformation and brings hard-won wisdom back to the ordinary world",
                            it = "Il protagonista ha vissuto una trasformazione interiore e riporta nel mondo ordinario una saggezza conquistata",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "External victory matters narratively because it reflects and proves the hero's internal growth.",
                        it = "La vittoria esterna conta sul piano narrativo perché riflette e dimostra la maturazione interiore dell'eroe.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is the main scholarly critique of applying the Hero's Journey rigidly to all literature?",
                        it = "Qual è la principale critica degli studiosi all'applicazione rigida del viaggio dell'eroe a tutta la letteratura?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "It can erase cultural specificity and turn storytelling into a predictable formula",
                            it = "Può cancellare la specificità culturale e trasformare la narrazione in una formula prevedibile",
                        ),
                        BilingualText(
                            en = "It only works for short lyric poetry",
                            it = "Funziona soltanto per la poesia lirica breve",
                        ),
                        BilingualText(
                            en = "Campbell never read any non-European myths",
                            it = "Campbell non lesse mai alcun mito extraeuropeo",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Many traditions value collective survival, cyclical renewal, or anti-heroic irony that do not fit a single quest template.",
                        it = "Molte tradizioni privilegiano la sopravvivenza collettiva, il rinnovamento ciclico o l'ironia antieroica, estranei a un unico schema.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "lit_narrator",
            discipline = KnowledgeDiscipline.LITERATURE,
            readMinutes = 4,
            title = BilingualText(
                en = "Unreliable Narrator",
                it = "Il narratore inaffidabile",
            ),
            hook = BilingualText(
                en = "\"True!—nervous—very, very dreadfully nervous I had been and am; but why will you say that I am mad?\" When Edgar Allan Poe's narrator insists on his sanity in the opening line of The Tell-Tale Heart, the reader immediately suspects the opposite.",
                it = "\"Vero! Nervoso — terribilmente, spaventosamente nervoso ero stato e sono; ma perché volete dire che sono pazzo?\" Quando il narratore de Il cuore rivelatore di Edgar Allan Poe insiste sulla propria sanità mentale fin dalla prima riga, il lettore sospetta subito il contrario.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Gap Between Teller and Truth",
                        it = "Lo scarto tra voce e verità",
                    ),
                    body = BilingualText(
                        en = "Literary critic Wayne C. Booth coined the term \"unreliable narrator\" in The Rhetoric of Fiction (1961) for a voice whose account clashes with the story's implied truth. Unreliability does not require deliberate deceit; it often stems from naivety, trauma, vanity, or blind loyalty to social norms. That tension turns the reader into an active investigator reading between the lines.",
                        it = "Il critico letterario Wayne C. Booth coniò il termine \"narratore inaffidabile\" in Retorica della narrativa (1961) per indicare una voce il cui resoconto stride con la verità implicita dell'opera. L'inaffidabilità non richiede una menzogna deliberata: nasce spesso da ingenuità, trauma, vanità o cieca fedeltà alle convenzioni sociali. Questa tensione trasforma il lettore in un investigatore attivo che legge tra le righe.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Faces of Self-Deception",
                        it = "I volti dell'autoinganno",
                    ),
                    body = BilingualText(
                        en = "Great fiction deploys unreliability across registers far subtler than outright madness. In Kazuo Ishiguro's The Remains of the Day, butler Stevens defends his employer's dignity while inadvertently exposing Nazi sympathies and his own repressed regret. In Italo Svevo's Zeno's Conscience, Zeno's endless \"last cigarettes\" turn psychoanalytic confession into a comedy of self-justification.",
                        it = "La grande narrativa usa l'inaffidabilità su registri molto più sottili della follia manifesta. In Quel che resta del giorno di Kazuo Ishiguro, il maggiordomo Stevens difende la dignità del suo padrone rivelando involontariamente simpatie naziste e il proprio rimpianto represso. Ne La coscienza di Zeno di Italo Svevo, le infinite \"ultime sigarette\" trasformano la confessione psicoanalitica in una commedia dell'autogiustificazione.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Why Cracks Feel Real",
                        it = "Perché le crepe suonano vere",
                    ),
                    body = BilingualText(
                        en = "An omniscient narrator delivers settled facts, whereas a biased voice mirrors how human memory actually edits and rationalizes experience. When small contradictions in dialogue or plot quietly undercut the narrator's framing, the reader enjoys the thrill of independent discovery. The device trains a sharper skepticism toward every real-world testimony—memoirs, pitches, and headlines alike.",
                        it = "Un narratore onnisciente consegna fatti già risolti, mentre una voce parziale rispecchia il modo reale in cui la memoria umana modifica e razionalizza l'esperienza. Quando piccole contraddizioni nei dialoghi o nella trama smentiscono sottilmente la versione di chi racconta, il lettore prova il piacere della scoperta autonoma. Il dispositivo allena uno scetticismo più acuto verso ogni testimonianza reale, dai saggi autobiografici ai titoli di giornale.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Unreliable narrators dramatize cognitive bias on the page, illustrating how selective memory and motivated reasoning bend evidence to protect the ego.",
                it = "I narratori inaffidabili mettono in scena i bias cognitivi sulla pagina, mostrando come memoria selettiva e ragionamento motivato pieghino le prove per proteggere l'ego.",
            ),
            relatedLessonId = "psy_biases",
            quoteText = BilingualText(
                en = "I have called a narrator reliable when he speaks for or acts in accordance with the norms of the work, unreliable when he does not.",
                it = "Ho definito affidabile un narratore quando parla o agisce in accordo con le norme dell'opera, e inaffidabile quando non lo fa.",
            ),
            quoteAuthor = "Wayne C. Booth",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How does an author usually signal that a narrator is unreliable?",
                        it = "In che modo un autore segnala di solito che un narratore è inaffidabile?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "By printing a warning footnote on every page",
                            it = "Stampando una nota di avvertimento a piè di pagina su ogni foglio",
                        ),
                        BilingualText(
                            en = "By writing exclusively in the third-person omniscient voice",
                            it = "Scrivendo esclusivamente in terza persona onnisciente",
                        ),
                        BilingualText(
                            en = "Through subtle contradictions between the narrator's claims and other clues in dialogue or events",
                            it = "Attraverso sottili contraddizioni tra le affermazioni del narratore e altri indizi nei dialoghi o nei fatti",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Unreliability emerges from the friction between what the narrator insists is true and what the rest of the text quietly reveals.",
                        it = "L'inaffidabilità emerge dall'attrito tra ciò che il narratore sostiene e ciò che il resto del testo lascia trasparire.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "In Kazuo Ishiguro's The Remains of the Day, what primarily makes butler Stevens unreliable?",
                        it = "In Quel che resta del giorno di Kazuo Ishiguro, che cosa rende principalmente inaffidabile il maggiordomo Stevens?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "He is trying to frame another character for a murder",
                            it = "Sta cercando di incastrare un altro personaggio per un omicidio",
                        ),
                        BilingualText(
                            en = "His emotional repression and rigid code of dignity blind him to painful truths he unwittingly reveals",
                            it = "La repressione emotiva e il rigido codice di dignità gli impediscono di vedere verità dolorose che rivela involontariamente",
                        ),
                        BilingualText(
                            en = "He cannot speak English fluently",
                            it = "Non parla fluentemente l'inglese",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Stevens is not a malicious liar; his self-deception creates tragic irony as the reader sees what he cannot admit to himself.",
                        it = "Stevens non mente per malizia: il suo autoinganno crea ironia tragica mentre il lettore vede ciò che lui non riesce ad ammettere.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why does using an unreliable narrator change the reader's role?",
                        it = "Perché l'uso di un narratore inaffidabile cambia il ruolo del lettore?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "It shifts the reader from passive listener to active interpreter weighing evidence",
                            it = "Trasforma il lettore da ascoltatore passivo a interprete attivo che soppesa gli indizi",
                        ),
                        BilingualText(
                            en = "It eliminates all ambiguity from the plot",
                            it = "Elimina qualsiasi ambiguità dalla trama",
                        ),
                        BilingualText(
                            en = "It guarantees a happy ending once the lie is exposed",
                            it = "Garantisce un lieto fine non appena la menzogna viene smascherata",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Because the storyteller's version cannot be taken at face value, the reader must reconstruct the deeper reality from textual clues.",
                        it = "Poiché la versione di chi narra non può essere presa alla lettera, il lettore deve ricostruire la realtà più profonda dagli indizi del testo.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "lit_wabisabi",
            discipline = KnowledgeDiscipline.LITERATURE,
            readMinutes = 4,
            title = BilingualText(
                en = "Wabi-Sabi",
                it = "Wabi-sabi: estetica dell'imperfezione",
            ),
            hook = BilingualText(
                en = "In sixteenth-century Kyoto, tea master Sen no Rikyu set aside gleaming imported porcelain in favor of rough, hand-molded clay bowls darkened by kiln ash. Where Renaissance Europe praised flawless marble symmetry, Japanese tea culture discovered quiet majesty in cracks, moss, and wear.",
                it = "Nella Kyoto del Cinquecento, il maestro del tè Sen no Rikyu accantonò le porcellane lucide importate preferendo ciotole d'argilla grezza modellate a mano e scurite dalla cenere della fornace. Mentre l'Europa rinascimentale celebrava la simmetria impeccabile del marmo, la cultura giapponese del tè scopriva una sobria maestà nelle crepe, nel muschio e nell'usura.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Impermanence and Patina",
                        it = "Impermanenza e patina",
                    ),
                    body = BilingualText(
                        en = "Rooted in Zen Buddhism and Muromachi-era aesthetics, wabi-sabi joins two distinct nuances. Wabi evokes austere simplicity, quiet solitude, and closeness to nature; sabi captures the beauty of age, weathering, and transience. Together they honor things that are imperfect, impermanent, and incomplete—recording time honestly instead of disguising it.",
                        it = "Radicato nel buddhismo Zen e nell'estetica dell'epoca Muromachi, il wabi-sabi unisce due sfumature distinte. Wabi evoca semplicità austera, solitudine quieta e vicinanza alla natura; sabi coglie la bellezza dell'età, dell'usura e della transitorietà. Insieme onorano ciò che è imperfetto, impermanente e incompiuto, registrando il tempo con onestà invece di mascherarlo.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Kintsugi as Visible History",
                        it = "Kintsugi come storia visibile",
                    ),
                    body = BilingualText(
                        en = "This sensibility takes physical form in kintsugi, the craft of mending broken ceramics with urushi lacquer dusted in powdered gold. Instead of hiding a fracture as a defect to erase, the bright seam becomes part of the vessel's biography and composition. Patient repair turns a shattered bowl into an irreplaceable singular work.",
                        it = "Questa sensibilità prende forma concreta nel kintsugi, l'arte di riparare la ceramica spezzata con lacca urushi cosparsa di polvere d'oro. Anziché nascondere la frattura come un difetto da cancellare, la venatura dorata entra nella biografia e nella composizione dell'oggetto. La riparazione paziente trasforma una ciotola rotta in un pezzo unico e irripetibile.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Beyond Sterile Polish",
                        it = "Oltre la lucidatura sterile",
                    ),
                    body = BilingualText(
                        en = "Mass production and algorithmic image filters train modern eyes to equate quality with glossy uniformity and zero blemish. Wabi-sabi inverts that standard, finding depth in weathered cedar, asymmetrical stoneware, and the hush after autumn rain. In prose and design alike, leaving breathing room and human grain often moves people far more than airtight perfection.",
                        it = "La produzione di massa e i filtri fotografici algoritmici abituano l'occhio moderno a identificare la qualità con l'uniformità lucida e priva di macchie. Il wabi-sabi rovescia questo criterio, trovando profondità nel cedro segnato dal tempo, nella ceramica asimmetrica e nel silenzio dopo la pioggia d'autunno. Nella scrittura come nel design, lasciare respiro e traccia umana commuove spesso più della perfezione asettica.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "While physics describes entropy as the irreversible drift toward wear and decay, wabi-sabi reframes that same arrow of time as a source of quiet aesthetic depth.",
                it = "Mentre la fisica descrive l'entropia come la deriva irreversibile verso usura e decadimento, il wabi-sabi rilegge la stessa freccia del tempo come fonte di sobria profondità estetica.",
            ),
            relatedLessonId = "sci_entropy",
            quoteText = BilingualText(
                en = "Are we to look at cherry blossoms only in full bloom, the moon only when it is cloudless?",
                it = "Dobbiamo forse guardare i fiori di ciliegio solo nel pieno della fioritura, e la luna soltanto quando il cielo è senza nuvole?",
            ),
            quoteAuthor = "Yoshida Kenko",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which three qualities sit at the heart of the wabi-sabi aesthetic?",
                        it = "Quali tre qualità stanno al cuore dell'estetica wabi-sabi?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Impermanence, imperfection, and incompleteness",
                            it = "Impermanenza, imperfezione e incompiutezza",
                        ),
                        BilingualText(
                            en = "Symmetry, opulence, and eternal permanence",
                            it = "Simmetria, opulenza e permanenza eterna",
                        ),
                        BilingualText(
                            en = "Speed, industrial uniformity, and high gloss",
                            it = "Velocità, uniformità industriale ed elevata lucentezza",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Wabi-sabi finds quiet value in transience, natural asymmetry, and marks of use rather than flawless uniformity.",
                        it = "Il wabi-sabi riconosce valore alla transitorietà, all'asimmetria naturale e ai segni del tempo anziché all'uniformità impeccabile.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How does the craft of kintsugi embody wabi-sabi philosophy?",
                        it = "In che modo l'arte del kintsugi incarna la filosofia wabi-sabi?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "By discarding chipped pottery immediately to preserve purity",
                            it = "Scartando subito le ceramiche scheggiate per preservare la purezza",
                        ),
                        BilingualText(
                            en = "By sanding ceramics down until no trace of repair remains",
                            it = "Levigando la ceramica finché non resta alcuna traccia della riparazione",
                        ),
                        BilingualText(
                            en = "By highlighting fracture lines with gold-dusted lacquer as part of the vessel's history",
                            it = "Mettendo in risalto le linee di frattura con lacca dorata come parte della storia dell'oggetto",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Kintsugi treats breakage and repair as honorable chapters in an object's life rather than flaws to conceal.",
                        it = "Il kintsugi tratta la rottura e la riparazione come capitoli degni della vita di un oggetto, non come difetti da occultare.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What distinction separates the two halves of the term \"wabi\" and \"sabi\"?",
                        it = "Quale sfumatura distingue le due metà del termine \"wabi\" e \"sabi\"?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Wabi means bright color and sabi means geometric proportion",
                            it = "Wabi indica il colore acceso e sabi indica la proporzione geometrica",
                        ),
                        BilingualText(
                            en = "Wabi refers to austere rustic simplicity, while sabi refers to the patina of age and weathering",
                            it = "Wabi richiama la semplicità austera e rustica, mentre sabi indica la patina del tempo e dell'usura",
                        ),
                        BilingualText(
                            en = "Wabi applies only to poetry and sabi applies only to gardens",
                            it = "Wabi si applica solo alla poesia e sabi soltanto ai giardini",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "The two concepts evolved separately before merging into a single aesthetic praising unadorned simplicity and graceful aging.",
                        it = "I due concetti si svilupparono separatamente prima di fondersi in un'estetica che celebra semplicità sobria e invecchiamento dignitoso.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "lit_golden",
            discipline = KnowledgeDiscipline.LITERATURE,
            readMinutes = 5,
            title = BilingualText(
                en = "Golden Ratio & Composition",
                it = "Sezione aurea e composizione",
            ),
            hook = BilingualText(
                en = "Divide a line so the whole relates to the longer segment just as the longer relates to the shorter, and you obtain phi—roughly 1.618—a ratio Euclid formalized over two millennia ago. Artists and designers have prized it ever since, though separating real craft from golden-ratio myth requires a disciplined eye.",
                it = "Dividi un segmento in modo che l'intero stia alla parte maggiore come la parte maggiore sta alla minore, e otterrai phi — circa 1,618 — una proporzione formalizzata da Euclide oltre duemila anni fa. Artisti e designer la apprezzano da allora, ma distinguere la vera maestria dal mito della sezione aurea richiede uno sguardo rigoroso.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Math Meets Visual Balance",
                        it = "Matematica ed equilibrio visivo",
                    ),
                    body = BilingualText(
                        en = "Euclid named this split the \"extreme and mean ratio\" in his Elements, and Renaissance friar Luca Pacioli later celebrated it in De divina proportione (1509), illustrated by Leonardo da Vinci. Closely linked to the Fibonacci sequence—whose consecutive ratios converge toward 1.618—it yields an asymmetric division that feels poised without turning static. Bookmakers, typographers, and painters have used nested rectangles and off-center anchors to guide the eye smoothly across a page.",
                        it = "Euclide chiamò questa divisione \"ragione estrema e media\" negli Elementi, e il frate rinascimentale Luca Pacioli la celebrò poi nel De divina proportione (1509), illustrato da Leonardo da Vinci. Legata alla successione di Fibonacci — i cui rapporti consecutivi convergono verso 1,618 — produce una ripartizione asimmetrica equilibrata ma mai statica. Tipografi, editori e pittori hanno usato rettangoli annidati e punti focali decentrati per guidare con naturalezza lo sguardo.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Fact Versus Golden Myth",
                        it = "Realtà contro mito aureo",
                    ),
                    body = BilingualText(
                        en = "Despite viral graphics superimposing spirals over seashells, stock charts, and the Parthenon, many claimed appearances of phi are retrospective curve-fitting. Real nautilus shells grow along logarithmic spirals whose expansion factors rarely match 1.618, and ancient Greek sources leave no evidence that the Parthenon's architects designed around phi. Sharp aesthetic literacy respects geometry without inventing mystical coincidences.",
                        it = "Nonostante le grafiche virali che sovrappongono spirali a conchiglie, grafici di borsa e al Partenone, molte presunte apparizioni di phi sono adattamenti forzati a posteriori. Le vere conchiglie di nautilus seguono spirali logaritmiche il cui fattore di crescita coincide raramente con 1,618, e le fonti greche non provano che gli architetti del Partenone abbiano progettato sulla sezione aurea. Un'autentica cultura estetica rispetta la geometria senza inventare coincidenze mistiche.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Why Asymmetry Holds Focus",
                        it = "Perché l'asimmetria tiene lo sguardo",
                    ),
                    body = BilingualText(
                        en = "Whether a layout uses phi, the simpler rule of thirds, or strong diagonal sightlines, the active principle is controlled tension. Dead-center symmetry projects stillness and formality; off-center balance introduces motion and makes negative space feel intentional. Proportions work not because one number is magical, but because consistent ratios organize hierarchy, rhythm, and visual breathing room.",
                        it = "Che un'impaginazione adotti phi, la più semplice regola dei terzi o forti diagonali visive, il principio attivo è la tensione controllata. La simmetria centrale trasmette quiete e solennità; l'equilibrio decentrato introduce movimento e rende intenzionale lo spazio negativo. Le proporzioni funzionano non perché un numero sia magico, ma perché rapporti coerenti organizzano gerarchia, ritmo e respiro visivo.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Renaissance workshops fused Euclid's geometry, linear perspective, and treatises like Pacioli's into a unified craft bridging mathematics and visual art.",
                it = "Le botteghe rinascimentali fusero la geometria di Euclide, la prospettiva lineare e trattati come quello di Pacioli in un mestiere unitario tra matematica e arti visive.",
            ),
            relatedLessonId = "hist_renaissance",
            quoteText = BilingualText(
                en = "Beauty is the reasoned harmony of all the parts within a body, so that nothing may be added, taken away, or altered, but for the worse.",
                it = "La bellezza è la ragionata armonia di tutte le parti di un insieme, tale che nulla si possa aggiungere, togliere o mutare se non in peggio.",
            ),
            quoteAuthor = "Leon Battista Alberti",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "How is the golden ratio (phi, approximately 1.618) mathematically defined?",
                        it = "Come è definita matematicamente la sezione aurea (phi, circa 1,618)?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "The ratio of a circle's circumference to its diameter",
                            it = "Il rapporto tra la circonferenza di un cerchio e il suo diametro",
                        ),
                        BilingualText(
                            en = "A division where the whole relates to the larger part just as the larger part relates to the smaller",
                            it = "Una divisione in cui l'intero sta alla parte maggiore come la parte maggiore sta alla minore",
                        ),
                        BilingualText(
                            en = "Any rectangle whose height is exactly twice its width",
                            it = "Qualsiasi rettangolo la cui altezza è esattamente il doppio della larghezza",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "That self-similar proportion—(a + b) / a = a / b—uniquely yields the irrational constant phi ≈ 1.618.",
                        it = "Quella proporzione autosimile — (a + b) / a = a / b — definisce in modo univoco la costante irrazionale phi ≈ 1,618.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What is a common misconception about the golden ratio in nature and architecture?",
                        it = "Qual è un equivoco diffuso sulla sezione aurea in natura e in architettura?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Claiming that nautilus shells and the Parthenon strictly follow 1.618 despite weak empirical evidence",
                            it = "Sostenere che le conchiglie di nautilus e il Partenone seguano rigidamente 1,618 nonostante prove empiriche deboli",
                        ),
                        BilingualText(
                            en = "Believing that Fibonacci ratios approach phi as the sequence grows",
                            it = "Credere che i rapporti di Fibonacci tendano a phi al crescere della successione",
                        ),
                        BilingualText(
                            en = "Noting that Luca Pacioli wrote about the proportion during the Renaissance",
                            it = "Osservare che Luca Pacioli scrisse su questa proporzione nel Rinascimento",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Fibonacci ratios genuinely converge to phi and Pacioli did publish on it, whereas many viral spiral overlays are loose curve-fitting.",
                        it = "I rapporti di Fibonacci convergono davvero a phi e Pacioli vi dedicò un trattato, mentre molte spirali virali sono sovrapposizioni arbitrarie.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Why do asymmetric systems like phi or the rule of thirds often engage viewers more dynamically than strict center-alignment?",
                        it = "Perché sistemi asimmetrici come phi o la regola dei terzi coinvolgono spesso l'osservatore in modo più dinamico della rigida centralità?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Human eyes are physically incapable of focusing on the center of a frame",
                            it = "L'occhio umano è fisicamente incapace di mettere a fuoco il centro di un'inquadratura",
                        ),
                        BilingualText(
                            en = "Asymmetry removes the need for hierarchy or contrast",
                            it = "L'asimmetria elimina la necessità di gerarchia o contrasto",
                        ),
                        BilingualText(
                            en = "Off-center balance creates controlled visual tension and activates negative space",
                            it = "L'equilibrio decentrato crea una tensione visiva controllata e valorizza lo spazio negativo",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Balanced asymmetry guides movement across the composition instead of locking the gaze into static symmetry.",
                        it = "L'asimmetria equilibrata guida il movimento dello sguardo lungo la composizione anziché bloccarlo in una simmetria statica.",
                    ),
                ),
            ),
        ),

        KnowledgeLesson(
            id = "lit_rhetoric",
            discipline = KnowledgeDiscipline.LITERATURE,
            readMinutes = 4,
            title = BilingualText(
                en = "Classical Rhetoric",
                it = "Retorica classica: Ethos, Pathos, Logos",
            ),
            hook = BilingualText(
                en = "Two speakers address an Athenian assembly with the exact same facts about a naval treaty; one carries the vote in ten minutes while the other is shouted down. Aristotle asked why bare truth so rarely persuades on its own—and mapped the architecture beneath every durable speech.",
                it = "Due oratori intervengono all'assemblea ateniese con gli stessi identici fatti su un trattato navale; uno vince il voto in dieci minuti mentre l'altro viene zittito. Aristotele si chiese perché la nuda verità convinca così raramente da sola, e mappò l'architettura di ogni discorso durevole.",
            ),
            cards = listOf(
                LessonCard(
                    heading = BilingualText(
                        en = "Three Modes of Persuasion",
                        it = "Le tre prove della persuasione",
                    ),
                    body = BilingualText(
                        en = "In his Rhetoric, Aristotle distinguished three complementary appeals available to any speaker. Ethos establishes character, competence, and goodwill; pathos engages the audience's emotions and moral stakes; logos builds structured argument from evidence and shared premises. Memorable persuasion rarely leans on a single pillar—it calibrates all three to the listeners in the room.",
                        it = "Nella Retorica, Aristotele distinse tre appelli complementari a disposizione di chi parla. L'ethos stabilisce carattere, competenza e buona fede; il pathos coinvolge le emozioni e i valori del pubblico; il logos costruisce un'argomentazione ordinata da prove e premesse condivise. La persuasione memorabile si appoggia raramente a un solo pilastro: calibra tutti e tre sugli ascoltatori presenti.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Balance and Kairos",
                        it = "Equilibrio e kairos",
                    ),
                    body = BilingualText(
                        en = "Logic without ethos feels suspect; emotion without logos slides into demagoguery; credentials without emotional resonance leave people indifferent. Classical rhetoricians also prized kairos—the opportune moment—recognizing that an argument's force depends on timing and context. Abraham Lincoln's Gettysburg Address achieved lasting power in just 272 words by aligning moral authority, shared grief, and constitutional logic at a turning point.",
                        it = "La logica senza ethos appare sospetta; l'emozione senza logos scivola nella demagogia; l'autorevolezza senza risonanza emotiva lascia indifferenti. I retori classici valorizzavano anche il kairos — il momento opportuno — consapevoli che la forza di un argomento dipende dal tempismo e dal contesto. Il discorso di Gettysburg di Abraham Lincoln raggiunse una forza duratura in sole 272 parole unendo autorità morale, lutto condiviso e logica costituzionale in un'ora decisiva.",
                    ),
                ),
                LessonCard(
                    heading = BilingualText(
                        en = "Civic Self-Defense",
                        it = "Autodifesa civica",
                    ),
                    body = BilingualText(
                        en = "Modern usage often reduces \"rhetoric\" to hollow spin, yet Aristotle viewed it as an essential defense for public judgment. Recognizing how speeches frame premises, manufacture outrage, or invoke borrowed authority lets you dissect advertisements, op-eds, and political pitches cleanly. Studying persuasion sharpens your own writing while making you far harder to manipulate.",
                        it = "L'uso moderno riduce spesso la \"retorica\" a vuota propaganda, ma Aristotele la considerava una difesa essenziale per il giudizio pubblico. Riconoscere come un discorso incornicia le premesse, accende indignazione o invoca autorità prese in prestito permette di smontare pubblicità, editoriali e comizi con lucidità. Studiare la persuasione affina la tua scrittura e ti rende molto più difficile da manipolare.",
                    ),
                ),
            ),
            connection = BilingualText(
                en = "Whereas classical rhetoric aims to move a public audience effectively, Socratic dialectic tests whether the underlying premises actually survive rigorous questioning.",
                it = "Mentre la retorica classica mira a convincere efficacemente un pubblico, la dialettica socratica mette alla prova le premesse sottostanti per verificare se reggono a un esame rigoroso.",
            ),
            relatedLessonId = "phil_socratic",
            quoteText = BilingualText(
                en = "Rhetoric may be defined as the faculty of observing in any given case the available means of persuasion.",
                it = "La retorica può essere definita come la facoltà di individuare in ogni caso particolare i mezzi disponibili di persuasione.",
            ),
            quoteAuthor = "Aristotle",
            quiz = listOf(
                QuizQuestion(
                    prompt = BilingualText(
                        en = "Which of Aristotle's three appeals focuses on establishing the speaker's trustworthiness and character?",
                        it = "Quale dei tre appelli di Aristotele punta a stabilire l'affidabilità e il carattere dell'oratore?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Logos",
                            it = "Logos",
                        ),
                        BilingualText(
                            en = "Pathos",
                            it = "Pathos",
                        ),
                        BilingualText(
                            en = "Ethos",
                            it = "Ethos",
                        ),
                    ),
                    correctIndex = 2,
                    explanation = BilingualText(
                        en = "Ethos grounds persuasion in the audience's perception of the speaker's credibility, competence, and goodwill.",
                        it = "L'ethos fonda la persuasione sulla percezione di credibilità, competenza e buona fede dell'oratore.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What did classical rhetoricians mean by \"kairos\"?",
                        it = "Che cosa intendevano i retori classici con \"kairos\"?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "Choosing the right moment and context so an argument lands with full force",
                            it = "Scegliere il momento e il contesto opportuni affinché un argomento colpisca con piena efficacia",
                        ),
                        BilingualText(
                            en = "Repeating the exact same slogan three times at the end of a speech",
                            it = "Ripetere esattamente lo stesso slogan tre volte alla fine di un discorso",
                        ),
                        BilingualText(
                            en = "Avoiding all emotional language in public debate",
                            it = "Evitare qualsiasi linguaggio emotivo nel dibattito pubblico",
                        ),
                    ),
                    correctIndex = 0,
                    explanation = BilingualText(
                        en = "Kairos refers to timeliness and situational fit—delivering the right appeal when listeners are ready to receive it.",
                        it = "Il kairos riguarda l'opportunità temporale e contestuale: formulare l'argomento giusto quando l'uditorio è pronto ad accoglierlo.",
                    ),
                ),
                QuizQuestion(
                    prompt = BilingualText(
                        en = "What risk arises when a speech relies heavily on pathos while neglecting logos?",
                        it = "Quale rischio sorge quando un discorso si affida fortemente al pathos trascurando il logos?",
                    ),
                    options = listOf(
                        BilingualText(
                            en = "The audience becomes bored by excessive statistical detail",
                            it = "Il pubblico si annoia per l'eccesso di dettagli statistici",
                        ),
                        BilingualText(
                            en = "Persuasion can degenerate into emotional manipulation unsupported by evidence",
                            it = "La persuasione può degenerare in manipolazione emotiva priva di fondamento probatorio",
                        ),
                        BilingualText(
                            en = "The speaker automatically loses all sense of timing",
                            it = "L'oratore perde automaticamente qualsiasi senso del tempismo",
                        ),
                    ),
                    correctIndex = 1,
                    explanation = BilingualText(
                        en = "Without reasoned evidence to anchor emotional appeals, rhetoric drifts toward demagoguery rather than sound judgment.",
                        it = "Senza prove ragionate a cui ancorare l'appello emotivo, la retorica scivola verso la demagogia anziché verso il buon giudizio.",
                    ),
                ),
            ),
        ),
    )
}
