"""Gera core/data/src/main/assets/fichas-pt.json.

Uso: python3 traduzir.py all.json biografias.json saida.json
  all.json         base da superhero-api 0.3.0
  biografias.json  {id: {text, url}}, gerado por biografias.py
"""
import json
import re
import sys
from pathlib import Path

AQUI = Path(__file__).parent
VAZIOS = {"", "-", "null", "None", "none", "Currently None", "Inapplicable", "Occupation unknown",
          "Place of birth unknown", "Base of operations unknown", "Your chest :)", "Professional Criminal",
          "Psychiatrist, teacher, adventurer, former special consultant to Gamma Base"}

ESPECIES = {
    "Human": "Humano", "Human / Radiation": "Humano (radiação)", "Cosmic Entity": "Entidade cósmica", "Cyborg": "Ciborgue",
    "Xenomorph XX121": "Xenomorfo XX121", "Android": "Androide", "Vampire": "Vampiro", "Mutant": "Mutante",
    "God / Eternal": "Deus / Eterno", "Symbiote": "Simbionte", "Atlantean": "Atlante", "Alien": "Alienígena",
    "New God": "Novo Deus", "Inhuman": "Inumano", "Metahuman": "Meta-humano", "Demon": "Demônio",
    "Human / Clone": "Humano / Clone", "Human-Kree": "Humano-kree", "Dathomirian Zabrak": "Zabrak de Dathomir",
    "Human / Cosmic": "Humano (cósmico)", "Human / Altered": "Humano (alterado)", "Kryptonian": "Kryptoniano",
    "Zen-Whoberian": "Zen-whoberiano", "Strontian": "Strontiano", "Saiyan": "Saiyajin", "Gorilla": "Gorila",
    "Rodian": "Rodiano", "Human-Vuldarian": "Humano-vuldariano", "Asgardian": "Asgardiano", "Demi-God": "Semideus",
    "Eternal": "Eterno", "Bolovaxian": "Bolovaxiano", "Czarnian": "Czarniano", "Martian": "Marciano",
    "Luphomoid": "Lufomoide", "Parademon": "Parademônio", "Talokite": "Talokiano", "Korugaran": "Korugariano",
    "Zombie": "Zumbi", "Human-Vulcan": "Humano-vulcano", "Human-Spartoi": "Humano-spartoi", "Tamaranean": "Tamaraneano",
    "Frost Giant": "Gigante de Gelo", "Amazon": "Amazona", "Mutant / Clone": "Mutante / Clone",
    "Yoda's species": "Espécie do Yoda", "Ungaran": "Ungarano",
}

LUGARES = [
    ("The Hall & The JLA Watchtower", "Sala de Justiça e Torre de Vigilância da Liga da Justiça"), ("The Xavier Institute", "Instituto Xavier"), ("the Phantom Zone", "Zona Fantasma"), ("the Batcave", "Batcaverna"),
    ("the Tanami Desert", "deserto de Tanami"), ("Avalon in Earth orbit", "Avalon, na órbita da Terra"), ("near the Shi'ar Galaxy", "perto da galáxia Shi'ar"), ("Stately Wayne Manor", "Mansão Wayne"), ("planet Luq", "planeta Luq"),
    ("Kree space", "espaço kree"), ("Department H", "Departamento H"), ("Sanctuary II", "Santuário II"), ("Braddock Lighthouse", "Farol Braddock"), ("Braddock Manor", "Mansão Braddock"), ("Alpha Centauri System", "sistema Alfa Centauri"),
    ("Australian Outback, Australia", "interior da Austrália"), ("Reaver Base", "Base dos Carniceiros"), ("New Warriors Crash Pad", "refúgio dos Novos Guerreiros"), ("Tibet", "Tibete"), ("New Korugar", "Nova Korugar"), ("San Francisco Bay", "baía de San Francisco"), ("Camp Hammond", "Campo Hammond"), ("Alaska", "Alasca"),
    ("New York City, New York State", "Nova York"), ("New York City, New York USA", "Nova York"),
    ("New York City, New York, USA", "Nova York"), ("New York City, New York", "Nova York"), ("New York City, NY", "Nova York"),
    ("New York, New York", "Nova York"), ("New York, NY", "Nova York"), ("New York State", "Nova York"),
    ("New York City", "Nova York"), ("New York", "Nova York"), ("Queens, NY", "Queens, Nova York"), ("CA USA", "Califórnia"),
    ("Los Angeles, CA", "Los Angeles, Califórnia"), ("Costa Verde, CA", "Costa Verde, Califórnia"), ("Odessa, TX", "Odessa, Texas"),
    ("Las Vegas, NV", "Las Vegas"), ("New Orleans, LA", "Nova Orleans"), ("Atlanta, GA", "Atlanta"), ("New Orleans, Louisiana", "Nova Orleans"),
    ("New Orleans", "Nova Orleans"), ("Chicago Illinois USA", "Chicago"), ("California", "Califórnia"), ("Florida", "Flórida"),
    ("Pennsylvania", "Pensilvânia"), ("Philadelphia", "Filadélfia"), ("Hawaii", "Havaí"), ("Louisiana", "Luisiana"),
    ("New Mexico", "Novo México"), ("New Jersey", "Nova Jersey"), ("Virginia", "Virgínia"), ("Nebraska", "Nebraska"),
    ("Westchester County", "condado de Westchester"), ("Westchester", "Westchester"), ("County Mayo", "condado de Mayo"),
    ("Cumberland County", "condado de Cumberland"), ("Caldecott County", "condado de Caldecott"), ("Franklin County", "condado de Franklin"),
    ("Gotham County", "condado de Gotham"), ("United States of America", "Estados Unidos"), ("United States", "Estados Unidos"),
    ("U.S.S.R.", "URSS"), ("USSR", "URSS"), ("USA", "Estados Unidos"), ("U.S.", "Estados Unidos"), ("United Kingdom", "Reino Unido"),
    ("England", "Inglaterra"), ("Scotland", "Escócia"), ("Ireland", "Irlanda"), ("Germany", "Alemanha"), ("Italy", "Itália"),
    ("Milan", "Milão"), ("France", "França"), ("Japan", "Japão"), ("Russia", "Rússia"), ("Moscow", "Moscou"), ("Siberia", "Sibéria"),
    ("Egypt", "Egito"), ("Cairo", "Cairo"), ("Greece", "Grécia"), ("Thebes", "Tebas"), ("Netherlands", "Países Baixos"), ("Vietnam", "Vietnã"),
    ("Yugoslavia", "Iugoslávia"), ("Croatia", "Croácia"), ("Canada", "Canadá"), ("Australian Outback", "interior da Austrália"),
    ("Australia", "Austrália"), ("South Africa", "África do Sul"), ("Africa", "África"), ("Dominican Republic", "República Dominicana"),
    ("Brazil", "Brasil"), ("Antarctica", "Antártida"), ("Europe", "Europa"), ("London", "Londres"), ("Prague", "Praga"),
    ("Bermuda Triangle", "Triângulo das Bermudas"), ("Bermuda", "Bermudas"), ("Caribbean Sea", "mar do Caribe"),
    ("Atlantic Ocean", "oceano Atlântico"), ("Hudson River", "rio Hudson"), ("Nile River", "rio Nilo"), ("Northwest Territories", "Territórios do Noroeste"),
    ("Lake Baikal", "lago Baikal"), ("Earth Orbit", "órbita da Terra"), ("Earth orbit", "órbita da Terra"), ("Counter-Earth", "Contra-Terra"),
    ("Earth-Prime", "Terra Primordial"), ("Earth", "Terra"), ("Mars", "Marte"), ("Blue Area of the Moon", "Área Azul da Lua"), ("Titan", "Titã"), ("Atlantis", "Atlântida"), ("Atlantean Royal Palace", "Palácio Real da Atlântida"),
    ("Negative Zone", "Zona Negativa"), ("Phantom Zone", "Zona Fantasma"), ("Antimatter Universe", "Universo de Antimatéria"),
    ("Anti-Matter Universe", "Universo de Antimatéria"), ("Milky Way", "Via Láctea"), ("Andromeda Galaxy", "galáxia de Andrômeda"),
    ("Andromeda galaxy", "galáxia de Andrômeda"), ("Shi'ar Galaxy", "galáxia Shi'ar"), ("Shi'ar Empire", "Império Shi'ar"), ("Spartoi Empire", "Império Spartoi"),
    ("New Genesis", "Nova Gênese"), ("United Planets", "Planetas Unidos"), ("Bizarro World", "Mundo Bizarro"), ("Death Star", "Estrela da Morte"),
    ("Wayne Manor", "Mansão Wayne"), ("Batcave", "Batcaverna"), ("Bl?dhaven", "Blüdhaven"), ("Bludhaven", "Blüdhaven"), ("Wayne Tower", "Torre Wayne"),
    ("Hall of Justice", "Sala de Justiça"), ("The Hall", "Sala de Justiça"), ("JLA Watchtower", "Torre de Vigilância da Liga da Justiça"),
    ("Justice League Watchtower", "Torre de Vigilância da Liga da Justiça"), ("Titans Tower", "Torre Titã"), ("Titans Island", "Ilha dos Titãs"),
    ("Tower of Fate", "Torre do Destino"), ("Gorilla City", "Cidade dos Gorilas"), ("Arkham Asylum", "Asilo Arkham"), ("Skull Island", "Ilha da Caveira"),
    ("Infinite Avengers Mansion", "Mansão Infinita dos Vingadores"), ("Avengers Mansion", "Mansão dos Vingadores"), ("Avengers Compound", "Complexo dos Vingadores"),
    ("Avengers Headquarters", "sede dos Vingadores"), ("Avengers Tower", "Torre dos Vingadores"), ("Stark Tower", "Torre Stark"),
    ("Baxter Building", "Edifício Baxter"), ("Fantastic Four headquarters", "sede do Quarteto Fantástico"),
    ("Professor Charles Xavier's Institute for Higher Learning", "Instituto Xavier"), ("Xavier Institute for Higher Learning", "Instituto Xavier"),
    ("Xavier Insitute for Higher Learning", "Instituto Xavier"), ("Xavier Institute of Higher Learning", "Instituto Xavier"), ("Xavier Institute", "Instituto Xavier"),
    ("Professor Xavier's School for Gifted Youngsters", "Escola Xavier para Jovens Superdotados"), ("Professor Xavier's School of Gifted Youngsters", "Escola Xavier para Jovens Superdotados"),
    ("Xavier's School for Gifted Youngsters", "Escola Xavier para Jovens Superdotados"), ("Jean Grey School for Higher Learning", "Escola Jean Grey"),
    ("X-Mansion", "Mansão X"), ("X-Men Headquarters", "sede dos X-Men"), ("Massachusetts Academy", "Academia de Massachusetts"),
    ("Hell's Kitchen", "Hell's Kitchen (Cozinha do Inferno)"), ("Hellfire Club mansion", "mansão do Clube do Inferno"), ("Hellcarrier", "Aeroporta-aviões"),
    ("S.H.I.E.L.D. Helicarrier", "Aeroporta-aviões da S.H.I.E.L.D."), ("Muir Isle", "Ilha Muir"), ("Muir Island", "Ilha Muir"), ("Monster Island", "Ilha dos Monstros"), ("Monster Isle", "Ilha dos Monstros"),
    ("Castle Doom", "Castelo do Destino"), ("Limbo", "Limbo"), ("Hell", "Inferno"), ("The Labyrinth", "O Labirinto"), ("Latveria", "Latvéria"),
    ("The Astral Plane", "Plano astral"), ("The Watchtower", "A Torre de Vigilância"), ("Serpent Citadel", "Cidadela da Serpente"), ("Knowhere", "Luganenhum"),
    ("Imperial Palace", "Palácio Imperial"), ("Imperial Royal Palace", "Palácio Real Imperial"), ("Celestial Ship", "Nave dos Celestiais"), ("Time Lab", "Laboratório do Tempo"),
    ("Columbia University", "Universidade Columbia"), ("Empire State University", "Universidade Empire State"), ("Ivy University", "Universidade Ivy"),
    ("Holy Ghost Church", "Igreja do Espírito Santo"), ("42nd Street", "Rua 42"), ("X-Factor Investigations Headquarters", "sede da X-Factor Investigações"), ("X-Factor Investigations", "X-Factor Investigações"),
    ("X-Factor headquarters", "sede da X-Factor"), ("X-Factor Headquarters", "sede da X-Factor"), ("X-Factor HQ", "sede da X-Factor"), ("New Warriors headquarters", "sede dos Novos Guerreiros"), ("New Warriors HQ", "sede dos Novos Guerreiros"), ("New Warriors", "Novos Guerreiros"),
    ("Ant-Man", "Homem-Formiga"), ("The Black Galaxy", "Galáxia Negra"), ("Burning Galaxy", "Galáxia Ardente"), ("Faltine Dimension", "Dimensão Faltine"), ("Brimstone Dimension", "Dimensão do Enxofre"),
    ("Dimension of Manifestations", "Dimensão das Manifestações"), ("Mount Olympus", "Monte Olimpo"), ("Olympus", "Olimpo"), ("Asteroid M", "Asteroide M"), ("New Atlantis", "Nova Atlântida"),
    ("Mutant Research Center", "Centro de Pesquisa Mutante"), ("Thunderbolts Mountain", "Montanha dos Thunderbolts"), ("Man-Thing's Swamp", "Pântano do Homem-Coisa"), ("Indiana", "Indiana"),
    ("Wundagore Mountain", "Montanha Wundagore"), ("Crystal Mountain", "Montanha de Cristal"), ("Argo City", "Argo"), ("Soul Gem", "Joia da Alma"), ("Dakota City", "Dakota"), ("Sector", "Setor"),
]

LUGARES_INTEIROS = {
    "Hell's Kitchen, New York, New York, Shadowland (formerly)": "Hell's Kitchen (Cozinha do Inferno), Nova York; antes Shadowland",
    "Volgograd (formerly Stalingrad), Russia": "Volgogrado (antiga Stalingrado), Rússia", "formely Atlantis": "Antes Atlântida", "Attilan, Blue Area of the Moon": "Attilan, Área Azul da Lua",
    "Base of operations unknown; formerly Xavier Institute, Salem Center, Westchester County, New York": "Desconhecida; antes Instituto Xavier, Salem Center, Nova York",
    "New Warriors Crash Pad, New York City, New York State; Avengers Mansion, New York City, New York State; and formerly Massachusetts Academy, Snow Valley, Massachusetts": "Refúgio dos Novos Guerreiros e Mansão dos Vingadores, Nova York; antes Academia de Massachusetts",
    "Unrevealed location in former East Germany": "Local não revelado na antiga Alemanha Oriental",
    "Xandar, a planet in the Tranta system, Andromeda galaxy": "Xandar, planeta do sistema Tranta, galáxia de Andrômeda",
    "Xander, planet in Tranta System, Andromeda Galaxy": "Xandar, planeta do sistema Tranta, galáxia de Andrômeda",
    "Within Eternity": "Dentro da Eternidade", "Planet of Arthros, Sector 17A, Negative Zone": "Planeta Arthros, setor 17A, Zona Negativa",
    "Moon of Qward": "Lua de Qward", "Isla des Demonas, Caribbean Sea": "Isla des Demonas, mar do Caribe", "Cassidy Keep, Ireland": "Castelo Cassidy, Irlanda",
    "Cassidy Keep, County Mayo, Ireland": "Castelo Cassidy, condado de Mayo, Irlanda", "League of Assassins (exact base is unknown)": "Liga dos Assassinos (base exata desconhecida)",
    "Gotham City, 25th Century": "Gotham City, século 25", "Created in the Beyond": "Criado no Além", "Presumed to be El Paso": "Provavelmente El Paso",
    "A mutant relocation camp in an undisclosed location on an alternate 21st Century Earth": "Um campo de realocação de mutantes, em local não revelado de uma Terra alternativa do século 21",
    "Unrevealed location in the 20th Century United States": "Local não revelado nos Estados Unidos do século 20",
    "Ust-Ordynski Collective, near Lake Baikal, Siberia, Russia": "Coletivo Ust-Ordynski, perto do lago Baikal, Sibéria, Rússia",
    "Created in Asgard": "Criado em Asgard", "Project: Armageddon base, Everglades, Florida": "Base do Projeto Armagedom, Everglades, Flórida",
    "The Dimension of Manifestations": "Dimensão das Manifestações", "Unrevealed, presumably in the American West": "Não revelado, provavelmente no oeste dos Estados Unidos",
    "(Galan) Taa; (Galactus) the Cosmic Egg": "Taa (como Galan); o Ovo Cósmico (como Galactus)", "Planet Zen Whoberi, Silican System, Milky Way": "Planeta Zen Whoberi, sistema Silicano, Via Láctea",
    "Created in Sinister's Labs, Nebraska": "Criada nos laboratórios do Senhor Sinistro, Nebraska", "Other Earth, 31st century": "Outra Terra, século 31",
    "Unrevealed, probably somewhere in Northern Europe": "Não revelado, provavelmente no norte da Europa", "Kvch (Technarchy?s home planet)": "Kvch (planeta natal da Tecnarquia)",
    "Island of Attilan, Atlantic Ocean": "Ilha de Attilan, oceano Atlântico", "Unnamed Atlantean outpost": "Posto avançado atlante sem nome", "Atlantis Outskirts": "Arredores da Atlântida",
    "Somewhere in the Bavarian Alps": "Algum lugar dos Alpes Bávaros", "Montreal, Qu?bec, Canada": "Montreal, Quebec, Canadá", "Presumably northern California - not confirmed": "Provavelmente o norte da Califórnia (não confirmado)",
    "Wundagore Mountain, Transia (in Eastern Europe)": "Montanha Wundagore, Transia (no leste da Europa)", "An unidentified village in Germany": "Uma vila não identificada na Alemanha",
    "The village of Kamekeri, Costa Verde": "Vila de Kamekeri, Costa Verde", "Near Resolute Bay, Northwest Territories, Canada": "Perto de Resolute Bay, Territórios do Noroeste, Canadá",
    "Nile River; Bioengineered at Oolong Island": "Rio Nilo; modificado na Ilha Oolong", "Detroit, Michigan (8th level of Hell after rebirth)": "Detroit, Michigan (oitavo nível do Inferno, após renascer)",
    "Project Cadmus cloning facility": "Instalação de clonagem do Projeto Cadmus", "Presumably Chicago Illinois USA": "Provavelmente Chicago", "Created in Cresskill, New Jersey": "Criada em Cresskill, Nova Jersey",
    "The Beehive, Shard Island, Atlantic Ocean": "A Colmeia, Ilha Shard, oceano Atlântico", "Somewhere in Ross and Cromarty, Scotland": "Algum lugar de Ross e Cromarty, Escócia",
    "The Facility, location unrevealed": "A Instalação, local não revelado", "American Northeast of Earth-295": "Nordeste dos Estados Unidos da Terra-295", "New York City area": "Região de Nova York",
    "New York area": "Região de Nova York",
    "currently New York City, formerly Asgard, formerly the fleet of Korbinite ships.": "Nova York; antes Asgard e a frota de naves korbinitas",
    "Formely; Hyssa, Metropolis": "Antes Hyssa, Metropolis", "United Planets, 31st century": "Planetas Unidos, século 31", "Earth, 31st century": "Terra, século 31", "21st Century Gotham City": "Gotham City, século 21",
    "Central Cityplex, 25th Century": "Central Cityplex, século 25",
    "Avengers Compound, Los Angeles; formerly Infinite Avengers Mansion; Captive aboard a Skrull ship; Avengers Mansion, New York City, New York": "Complexo dos Vingadores, Los Angeles; antes Mansão Infinita dos Vingadores, prisioneiro numa nave skrull e Mansão dos Vingadores, Nova York",
    "Muir Island, off the coast of Scotland. formerly Massachusetts Academy; Xavier Institute": "Ilha Muir, na costa da Escócia; antes Academia de Massachusetts e Instituto Xavier",
    "Formerly Oracle's clock tower in Gotham City; formerly Seattle, Washington; formerly Star City, California; formerly New York City, New York (as a member of the JSA); currently mobile": "Itinerante; antes torre do relógio da Oráculo em Gotham City, Seattle, Star City e Nova York (com a Sociedade da Justiça)",
    "The Xavier Institute, Salem Center, Westchester County, New York State, (former) The Alley (beneath Manhattan's surface), X-Factor I's sentient starship": "Instituto Xavier, Salem Center, Nova York; antes O Beco (sob Manhattan) e a nave consciente da X-Factor",
    "Lighthouse, Earth Orbit; Starlight Citadel, Otherworld; formerly Braddock Manor; Braddock Lighthouse, England; New York City (during exchange trip, specifically Peter Parker's Manhattan apartment); flat near Thames University, London": "Farol, na órbita da Terra; Cidadela da Luz das Estrelas, Outro Mundo; antes Mansão Braddock, Farol Braddock, Nova York (no apartamento de Peter Parker) e Londres",
    "Primarily Fawcett City.": "Principalmente Fawcett City", "(before death) Paris, France (formerly) Moscow, USSR; Los Angeles, California, United States": "Paris, França (antes de morrer); antes Moscou e Los Angeles",
    "Mobile, Realm of the Just Dead": "Itinerante; Reino dos Recém-Mortos", "The Labyrinth (exact location is currently unknown)": "O Labirinto (local exato desconhecido)",
    "New York, formerly Valley of the Sleeping Dragon in China": "Nova York; antes Vale do Dragão Adormecido, na China", "Mobile; usually in space": "Itinerante, geralmente no espaço",
    "Los Angeles, California (previously Manchester, Alabama, briefly Denver, Colorado, then Keystone City, Kansas)": "Los Angeles, Califórnia; antes Manchester, Denver e Keystone City",
    "Worldship (aka Taa II); though he is generally mobile throughout the universe via his spherical starship in search of suitable planets to consume.": "Nave-mundo Taa II; percorre o universo em busca de planetas para consumir",
    "C.I.T.T.; formerly Godthab Omega, Monster Island, Sanctuary II and the pocket-dimension within the Soul Gem; Earth-7528": "C.I.T.T.; antes Godthab Omega, Ilha dos Monstros, Santuário II e a dimensão dentro da Joia da Alma",
    "Chandilar, Shi'ar Galaxy; mobile throughout the Shi'ar Empire and surrounding galaxies.": "Chandilar, galáxia Shi'ar; circula pelo Império Shi'ar e galáxias vizinhas", "Mobile, Quentin Carnival": "Itinerante; Parque Quentin",
    "H.A.M.M.E.R. base; formerly Avengers Tower, New York City, New York": "Base da M.A.R.T.E.L.O.; antes Torre dos Vingadores, Nova York", "Area 13 (the Howling Commandos' base)": "Área 13 (base do Comando Selvagem)",
    "(Banner) Hulkbuster Base, New Mexico, (Hulk) mobile, but prefers New Mexico": "Base Hulkbuster, Novo México (como Banner); itinerante, com preferência pelo Novo México (como Hulk)",
    "St. Roch, Louisiana, JLA Watchtower; formerly Manhattan, New York (as a member of the JSA)": "St. Roch, Luisiana; Torre de Vigilância da Liga da Justiça; antes Manhattan (com a Sociedade da Justiça)",
    "Mobile; primarily Gotham City and Metropolis": "Itinerante; principalmente Gotham City e Metropolis",
    "A penthouse in New York City; formerly Fisk Tower in New York City, a mansion in Westchester County, Las Vegas.": "Uma cobertura em Nova York; antes Torre Fisk, uma mansão em Westchester e Las Vegas",
    "formerly Ruth Aldine's mind, Utopia, San Francisco Bay, California; Westcliffe, Colorado; \"No-Time\"; Moira MacTaggart's Mutant Research Center, Muir Island, off the coast of Scotland; Haifa; Paris, France": "Antes a mente de Ruth Aldine, Utopia, Westcliffe, \"Não-Tempo\", Centro de Pesquisa Mutante da Ilha Muir, Haifa e Paris",
    "Mobile throughout several galaxies": "Itinerante por várias galáxias", "mobile throughout the universe": "Itinerante pelo universo", "Garvin's Garage, Queens, New York": "Oficina do Garvin, Queens, Nova York",
    "Currently unrevealed, formerly Asteroid M; various hidden bases on Earth including one in Antarctica; an island in the Bermuda Triangle; Professor Xavier's School for Gifted Youngsters, Salem Center, Westchester County, New York": "Não revelada; antes Asteroide M, bases escondidas (uma na Antártida), uma ilha no Triângulo das Bermudas e Escola Xavier",
    "Prometheus Corporation; formerly Dragon of Heaven; Palace of the Star Dragon in the Valley of Spirits.": "Corporação Prometheus; antes Dragão do Céu e Palácio do Dragão Estelar, no Vale dos Espíritos",
    "Mobile, though he generally operates out of Metropolis": "Itinerante, geralmente em Metropolis", "Many bases throughout the world including his State Home for Foundlings and the Center for Homo Superior Medical Care.": "Várias bases pelo mundo, como um orfanato e um centro médico para o Homo superior",
    "New York City, New York State (Earth-1610) formerly New York City, New York (Earth-616)": "Nova York (Terra-1610); antes Nova York (Terra-616)",
    "Ultimate Universe; formerly New Atlantis, Utopia, San Francisco Bay, California; Atlantis; Necropolis, Wakanda; occasionally mobile": "Universo Ultimate; antes Nova Atlântida, Utopia, Atlântida e Necrópole de Wakanda",
    "Mobile & Xandar, also formerly New Warriors headquarters": "Itinerante e Xandar; antes sede dos Novos Guerreiros", "World-ship of Galactus": "Nave-mundo de Galactus", "City of Asgard, Asgard": "Cidade de Asgard, Asgard", "Central Park Citadel, Astral Fortress": "Cidadela do Central Park, Fortaleza Astral",
    "A submarine somewhere in the Atlantic Ocean, formerly London, United Kingdom": "Um submarino no oceano Atlântico; antes Londres, Reino Unido", "Mobile, usually in New York City": "Itinerante, geralmente em Nova York",
    "New York City, New York, USA; formerly Canada, Croatia, formerly Yugoslavia": "Nova York; antes Canadá e Croácia (então Iugoslávia)",
    "Currently a castle on the Hudson River in upstate New York that is owned by the High Evolutionary; (former) Transia; Avengers Mansion, Manhattan; Avengers Compound, Palos Verdes, California; X-Factor headquarters, Washington D. C.": "Um castelo do Alto Evolucionário às margens do rio Hudson; antes Transia, Mansão dos Vingadores, Complexo dos Vingadores e sede da X-Factor",
    "The Hall & JLA Watchtower; New York City; formerly Titans Tower, Station Markovia, and Gabriel's Horn": "Sala de Justiça e Torre de Vigilância; Nova York; antes Torre Titã, Estação Markóvia e Gabriel's Horn",
    "Knowhere; Formerly Hala, mobile aboard the Rakk'n'Ruin Halfworld, Keystone Quadrant": "Luganenhum; antes Hala e o Mundo Partido, a bordo da Rakk'n'Ruin",
    "The Watchtower (on top of Stark Tower, where it was formerly located before all memory of him disappeared)": "A Torre de Vigilância, no topo da Torre Stark",
    "Xavier Insitute for Higher Learning, Salem Center, New York, formerly Muir Island off the coast of Scotland, formerly Excalibur's Lighthouse, formerly Braddock Manor, England": "Instituto Xavier, Salem Center, Nova York; antes Ilha Muir, Farol da Excalibur e Mansão Braddock",
    "Law offices of Goodman, Lieber, Kurtzberg, & Holliway; formerly Avengers Mansion; Baxter Building, Four Freedoms Plaza": "Escritório de advocacia Goodman, Lieber, Kurtzberg e Holliway; antes Mansão dos Vingadores e Edifício Baxter",
    "Sims Tower, Times Square, Manhattan, New York City, New York; formerly Sims Tower, Times Square, Manhattan, New York City, New York, Earth-3145; Central Park, Manhattan, New York City, New York, Earth-13": "Torre Sims, Times Square, Nova York; antes Terra-3145 e Terra-13",
    "Empire State University and Avengers Mansion, New York City, NY": "Universidade Empire State e Mansão dos Vingadores, Nova York", "Manhattan, New York City; Formerly Beverly Hills, California; later Blue Valley, Nebraska; later Metropolis": "Manhattan; antes Beverly Hills, Blue Valley e Metropolis",
    "Titans Tower, formerly Abandoned Gas Station of Solitude, Dakota City": "Torre Titã; antes Posto de Gasolina Abandonado da Solidão, Dakota", "Steelworks, Metropolis; formerly Jersey City and Washington D.C.": "Steelworks, Metropolis; antes Jersey City e Washington",
    "currently a recreation of Earth-Prime, formerly Qward, Anti-Matter Universe.": "Uma recriação da Terra Primordial; antes Qward, Universo de Antimatéria", "Mobile; United Sisterhood Republic of North America": "Itinerante; República da Irmandade Unida da América do Norte",
    "former) Factor Three headquarters, Europe; Beat Street Club, New York City": "Antes sede da Factor Three, na Europa; Beat Street Club, Nova York", "Counter-Earth, later mobile": "Contra-Terra, depois itinerante",
    "Fantastic Four headquarters, New York City, and Keewazi Reservation, Oklahoma": "Sede do Quarteto Fantástico, Nova York, e Reserva Keewazi, Oklahoma", "Keewazi Reservation, Oklahoma": "Reserva Keewazi, Oklahoma",
    "Bagalia; A.I.M Island, Taskmaster's Academy": "Bagalia; Ilha da I.M.A.; Academia do Treinador", "Camp Hammond; FormerlyNew York City, Formerly Asgard": "Campo Hammond; antes Nova York e Asgard", "Planet of Arthros": "Planeta Arthros",
    "Captain": None,
    "(current) Emma Frost operates from the Massachusetts Academy, Snow Valley, Massachusetts, (former) Hellfire Club mansion in New York City, a home in the Berkshire Mountains in Massachusetts (near the Massachusetts Academy), and places of residence in vari": "Academia de Massachusetts, Snow Valley; antes mansão do Clube do Inferno em Nova York e uma casa nas montanhas Berkshire",
    "(current) Professor Charles Xavier's Institute for Higher Learning, Salem Center, Westchester County, New York (former) Muir Isle, Scotland,; a loft in Soho, Manhattan, Ust-Ordynski Collective, Lake Baikal, Siberia, U.S.S.R., X-Men Headquarters in Austra": "Instituto Xavier, Salem Center, Nova York; antes Ilha Muir, um loft no Soho, o Coletivo Ust-Ordynski, na Sibéria, e a sede dos X-Men na Austrália",
    "Mobile; formerly Adirondack Mountains, Xavier's School for Gifted Youngsters": "Itinerante; antes montanhas Adirondack e Escola Xavier",
}

# (inglês, artigo, português). O artigo entra em "aliado dos Vingadores".
EQUIPES = [(e, a, p) for a, pares in {
    "os": {"The Avengers": "Vingadores", "Avengers West Coast": "Vingadores da Costa Oeste", "West Coast Avengers": "Vingadores da Costa Oeste", "East Coast Avengers": "Vingadores da Costa Leste", "Secret Avengers": "Vingadores Secretos",
           "Mighty Avengers": "Poderosos Vingadores", "New Avengers": "Novos Vingadores", "Dark Avengers": "Vingadores Sombrios", "Young Avengers": "Jovens Vingadores", "Uncanny Avengers": "Fabulosos Vingadores", "Great Lakes Avengers": "Vingadores dos Grandes Lagos",
           "Avengers": "Vingadores", "Secret Defenders": "Defensores Secretos", "Defenders": "Defensores", "New Teen Titans": "Novos Titãs", "Teen Titans": "Jovens Titãs", "New Titans": "Novos Titãs", "Titans East": "Titãs da Costa Leste", "Titans West": "Titãs da Costa Oeste", "Titans": "Titãs",
           "Masters of Evil": "Mestres do Terror", "Outsiders": "Renegados", "New Mutants": "Novos Mutantes", "New Warriors": "Novos Guerreiros", "Heralds of Galactus": "Arautos de Galactus", "Horsemen of Apocalypse": "Cavaleiros do Apocalipse", "Acolytes": "Acólitos", "New X-Men": "Novos X-Men", "Young X-Men": "Jovens X-Men", "X-Treme X-Men": "X-Treme X-Men", "X-Men": "X-Men",
           "Seven Soldiers of Victory": "Sete Soldados da Vitória", "Guardians of the Galaxy": "Guardiões da Galáxia", "Heroes for Hire": "Heróis de Aluguel", "Heroes For Hire": "Heróis de Aluguel", "Villains for Hire": "Vilões de Aluguel", "Champions of Los Angeles": "Campeões de Los Angeles", "The Champions": "Campeões", "Champions": "Campeões", "Invaders": "Invasores", "Inhumans": "Inumanos", "Universal Inhumans": "Inumanos Universais",
           "New Gods": "Novos Deuses", "Olympian Gods": "Deuses Olímpicos", "Midnight Sons": "Filhos da Meia-Noite", "Illuminati": "Illuminati", "Enforcers": "Executores", "Exiles": "Exilados", "Freedom Fighters": "Combatentes da Liberdade", "All-Winners Squad": "All-Winners Squad", "Super Buddies": "Superamigos", "New Guardians": "Novos Guardiões", "Gladiators": "Gladiadores", "Howling Commandos": "Comandos Selvagens", "Young Allies": "Jovens Aliados", "Challengers From Beyond": "Desafiadores do Além", "Challengers from Beyond": "Desafiadores do Além", "Asgardians": "Asgardianos", "The Gods of Asgard": "Deuses de Asgard", "Agents of Atlas": "Agentes de Atlas", "Frost Giants": "Gigantes de Gelo", "Storm Giants": "Gigantes da Tempestade", "Nightstalkers": "Caçadores da Noite", "Fallen Angels": "Anjos Caídos", "Lords of the Netherworlds": "Senhores dos Mundos Inferiores", "Sons of Yinsen": "Filhos de Yinsen", "Z-Fighters": "Guerreiros Z", "Marvel Knights": "Cavaleiros Marvel", "Star Masters": "Mestres Estelares", "Green Lantern Corps": "Lanternas Verdes", "Martians": "Marcianos", "Argonauts": "Argonautas", "Sentinels of Magic": "Sentinelas da Magia", "Infected": "Infectados", "The Infected": "Infectados", "Emissaries of Evil": "Emissários do Mal", "Knights of Wundagore": "Cavaleiros de Wundagore", "Knights of Pendragon": "Cavaleiros de Pendragon", "Nine": "Nove", "Utopians": "Utópicos", "Genoshan Mutates": "Mutados de Genosha", "Redeemers": "Redentores", "Exterminators": "Exterminadores", "X-Terminators": "X-Terminators", "The Twelve": "Doze", "Planeteers": "Planeteers", "Secret Warriors": "Guerreiros Secretos", "Dark Descendants": "Descendentes Sombrios", "Genoshan Magistrates": "Magistrados de Genosha", "Titans Three": "Três Titãs", "Hulkbusters": "Caça-Hulk", "Champions of Xandar": "Campeões de Xandar", "Purple Children": "Filhos Púrpura", "Green Berets": "Boinas Verdes", "Eskimo Gods": "Deuses Inuítes", "Watchers": "Vigias", "The Watchers": "Vigias", "Outlaws": "Foras da Lei", "Wanderers": "Errantes", "Defenders for a Day": "Defensores por um dia", "Defenders for a day": "Defensores por um dia", "Defender for a day": "Defensores por um dia", "Monster Hunters": "Caçadores de Monstros", "Avatars": "Avatares", "Seven Brides of Set": "Sete Noivas de Set", "Starjammers": "Piratas Siderais", "Corsairs": "Corsários", "Thunderbolts": "Thunderbolts", "Rangers": "Rangers"},
    "as": {"Birds of Prey": "Aves de Rapina", "S.T.A.R. Labs": "Laboratórios S.T.A.R.", "Wayne Enterprises": "Empresas Wayne", "Stark Industries": "Indústrias Stark", "Stark Enterprises": "Empresas Stark", "Hammer Industries": "Indústrias Hammer", "Lady Liberators": "Libertadoras", "Female Furies": "Fúrias Femininas", "Graces": "Graças"},
    "a": {"Justice League of America": "Liga da Justiça da América", "Justice League Of America": "Liga da Justiça da América", "Justice League International": "Liga da Justiça Internacional", "Justice League Internationa": "Liga da Justiça Internacional", "Justice League Europe": "Liga da Justiça Europa", "Justice League Task Force": "Força-Tarefa da Liga da Justiça", "Justice League Elite": "Liga da Justiça Elite", "Justice League Unlimited": "Liga da Justiça Sem Limites", "Justice League Detroit": "Liga da Justiça Detroit", "Justice League Dark": "Liga da Justiça Sombria", "Justice League Antarctica": "Liga da Justiça Antártida", "Justice League Reserve": "Reserva da Liga da Justiça", "Justice League of Apostles": "Liga da Justiça dos Apóstolos", "Justice League of Aliens": "Liga da Justiça dos Alienígenas", "Justice League of Amazons": "Liga da Justiça das Amazonas", "Justice League": "Liga da Justiça", "JLA": "Liga da Justiça", "JSA Reserves": "Reserva da Sociedade da Justiça", "JSA": "Sociedade da Justiça", "Justice Society of America": "Sociedade da Justiça da América", "Extreme Justice": "Justiça Extrema", "Young Justice": "Justiça Jovem",
          "The Injustice League": "Liga da Injustiça", "Injustice League": "Liga da Injustiça", "Injustice Society": "Sociedade da Injustiça", "Injustice Gang": "Gangue da Injustiça", "Secret Society of Super-Villains": "Sociedade Secreta dos Supervilões", "Secret Society of Super Villains": "Sociedade Secreta dos Supervilões", "The Secret Society of Super Villains": "Sociedade Secreta dos Supervilões", "Secret Society of Supervillains": "Sociedade Secreta dos Supervilões", "Society of Supervillains": "Sociedade dos Supervilões", "Society of Villains": "Sociedade dos Vilões", "Secret Society": "Sociedade Secreta", "The Society": "Sociedade", "the Society": "Sociedade",
          "Batman Family": "Família Batman", "The Batman Family": "Família Batman", "Flash Family": "Família Flash", "Aquaman Family": "Família Aquaman", "Hulk Family": "Família Hulk", "Superman Family": "Família Superman", "Marvel Family": "Família Marvel", "Black Marvel Family": "Família Marvel Negra", "Kent Family": "Família Kent", "Son family": "Família Son", "Carnage Family": "Família Carnificina", "Inhuman Royal Family": "Família Real Inumana", "Atlantean Royal Family": "Família Real Atlante", "Incredible Family": "Família Incrível", "Royal Family": "Família Real",
          "Black Lantern Corps": "Tropa dos Lanternas Negros", "White Lantern Corps": "Tropa dos Lanternas Brancos", "Blue Lantern Corps": "Tropa dos Lanternas Azuis", "Red Lantern Corps": "Tropa dos Lanternas Vermelhos", "Alpha Lantern Corps": "Tropa dos Lanternas Alfa", "Sinestro Corps": "Tropa Sinestro", "Nova Corps": "Tropa Nova", "Thor Corps": "Tropa Thor", "Captain Britain Corps": "Tropa Capitão Britânia", "Deadpool Corps": "Tropa Deadpool", "Indigo Tribe": "Tribo Índigo", "Legion of Super-Heroes": "Legião dos Super-Heróis", "The Legion of Super-Heroes": "Legião dos Super-Heróis", "Legion of Super-Villains": "Legião dos Supervilões", "The Legion of Doom": "Legião do Mal", "Legion of Doom": "Legião do Mal", "Lethal Legion": "Legião Letal", "Legion of Monsters": "Legião dos Monstros", "Legion of the Unliving": "Legião dos Mortos-Vivos", "Legion of the Night": "Legião da Noite", "Liberty Legion": "Legião da Liberdade", "League of Assassins": "Liga dos Assassinos", "Joker League of Anarchy": "Liga da Anarquia do Coringa", "League of Losers": "Liga dos Perdedores",
          "Alpha Flight": "Tropa Alfa", "Omega Flight": "Tropa Ômega", "Gamma Flight": "Tropa Gama", "Beta Flight": "Tropa Beta", "Doom Patrol": "Patrulha do Destino", "Generation X": "Geração X", "Brotherhood of Evil Mutants": "Irmandade de Mutantes", "Brotherhood Of Evil Mutants": "Irmandade de Mutantes", "Brotherhood of Mutants": "Irmandade de Mutantes", "Brotherhood Of Mutants": "Irmandade de Mutantes", "Brotherhood of Evil": "Irmandade do Mal", "Brotherhood": "Irmandade", "Queen's Vengeance": "Vingança da Rainha", "Queen?s Vengeance": "Vingança da Rainha", "Serpent Society": "Sociedade da Serpente", "Serpent Squad": "Esquadrão Serpente", "Freedom Force": "Força Federal", "Initiative": "Iniciativa", "The Initiative": "Iniciativa", "United Front": "Frente Unida", "Hydra": "Hidra", "HYDRA": "Hidra", "A.I.M.": "I.M.A.", "AIM": "I.M.A.", "Infinity Watch": "Guarda do Infinito", "Future Foundation": "Fundação Futuro", "Imperial Guard": "Guarda Imperial", "Royal Guard": "Guarda Real", "Winter Guard": "Guarda Invernal", "Jedi Order": "Ordem Jedi", "New Jedi Order": "Nova Ordem Jedi", "New Republic": "Nova República", "Galactic Republic": "República Galáctica", "Alliance to Restore the Republic": "Aliança Rebelde", "Starfleet": "Frota Estelar", "Federation": "Federação", "Phoenix Five": "Quinteto Fênix", "Cabal": "Cabala", "The Cabal": "Cabala", "Royal Canadian Mounted Police": "Polícia Montada do Canadá", "Hand": "Tentáculo", "The Hand": "Tentáculo", "Catholic Church": "Igreja Católica", "Navy": "Marinha", "Royal Navy": "Marinha Real Britânica", "United States Air Force": "Força Aérea dos Estados Unidos", "USAF": "Força Aérea dos Estados Unidos", "Avengers Academy": "Academia dos Vingadores", "Braddock Academy": "Academia Braddock", "Extinction Team": "Equipe Extinção", "Project Cadmus": "Projeto Cadmus", "Superman Revenge Squad": "Esquadrão Vingança contra Superman", "Weapon Plus": "Arma Extra", "National Supers Agency": "Agência Nacional de Supers", "Mutant Liberation Front": "Frente de Libertação Mutante", "MLF": "Frente de Libertação Mutante", "X-Corporation": "Corporação X", "X-Factor": "X-Factor", "X-Force": "X-Force", "Phalanx": "Falange", "Squadron Supreme": "Esquadrão Supremo", "Maggia": "Maggia", "Shadowpact": "Pacto das Sombras", "S.H.I.E.L.D.": "S.H.I.E.L.D.", "H.A.M.M.E.R.": "M.A.R.T.E.L.O.", "Central Intelligence Agency (CIA)": "CIA", "C.I.A.": "CIA", "CIA": "CIA", "The FBI": "FBI", "F.B.I.": "FBI", "NASA": "NASA", "KGB": "KGB", "NYPD": "polícia de Nova York", "Fantastic Force": "Força Fantástica", "Nazi Party": "Partido Nazista", "Firestorm Matrix": "Matriz do Nuclear", "Bureau for Paranormal Research and Defense": "B.P.D.P.", "Slayer Army": "Exército das Caça-Vampiros", "Scooby Gang": "Turma do Scooby", "Spider-Army": "Exército-Aranha", "Circus of Crime": "Circo do Crime", "All-Star Squadron": "Comando Invencível", "Commission on Superhuman Activities": "Comissão de Atividades Super-Humanas", "Alliance of Evil": "Aliança do Mal", "Order": "Ordem", "Corporation": "Corporação", "Agenda": "Agenda", "Court of Otherworld": "Corte do Outro Mundo", "X-Factor Investigations": "X-Factor Investigações", "Prometheus Corporation": "Corporação Prometheus", "Shadow Mob": "Máfia das Sombras", "Olympia Corp.": "Olympia Corp.", "Facility": "Instalação", "Cairo?s Thieves Quarter": "guilda dos ladrões do Cairo", "Underground": "Resistência", "The Underground": "Resistência", "SHIELD": "S.H.I.E.L.D.", "Torch of Liberty": "Tocha da Liberdade"},
    "o": {"Fantastic Four": "Quarteto Fantástico", "Frightful Four": "Quarteto Terrível", "Fearsome Foursome": "Quarteto do Medo", "Suicide Squad": "Esquadrão Suicida", "Hellfire Club": "Clube do Inferno", "The Inner Circle of the Hellfire Club": "Círculo Interno do Clube do Inferno", "Sinister Six": "Sexteto Sinistro", "Sinister Seven": "Sinistro Sete", "Sinister Twelve": "Doze Sinistros", "Sinister Syndicate": "Sindicato Sinistro", "Savage Six": "Sexteto Selvagem", "Secret Six": "Sexteto Secreto", "Weapon X": "Arma X", "Weapon X Program": "Programa Arma X", "Team Arrow": "Time Arqueiro", "Team X": "Equipe X", "Team Superman": "Equipe Superman", "Team Deadpool": "Equipe Deadpool", "Daily Bugle": "Clarim Diário", "Galactic Council": "Conselho Galáctico", "Galactic Empire": "Império Galáctico", "Watchers Council": "Conselho dos Sentinelas", "Council of Kangs": "Conselho de Kangs", "Council of Godheads": "Conselho das Divindades", "U.S. Marine Corps": "Corpo de Fuzileiros Navais dos Estados Unidos", "US Marine Corps": "Corpo de Fuzileiros Navais dos Estados Unidos", "US Marine Corp": "Corpo de Fuzileiros Navais dos Estados Unidos", "United States Marine Corps": "Corpo de Fuzileiros Navais dos Estados Unidos", "U.S. Army": "Exército dos Estados Unidos", "US Army": "Exército dos Estados Unidos", "United States Army": "Exército dos Estados Unidos", "Canadian Army": "Exército do Canadá", "U.S. Secret Service": "Serviço Secreto dos Estados Unidos", "United States Department of Defense.": "Departamento de Defesa dos Estados Unidos", "Secret Intelligence Service": "Serviço Secreto de Inteligência", "God Squad": "Esquadrão Divino", "Gotham City Police Department": "Departamento de Polícia de Gotham City", "Keystone Police Department": "Departamento de Polícia de Keystone City", "Chicago Police Department": "Departamento de Polícia de Chicago", "Bludhaven Police Department": "Departamento de Polícia de Blüdhaven", "Burton Canyon Police Department": "Departamento de Polícia de Burton Canyon", "Order of St. Dumas": "Ordem de São Dumas", "Power Pack": "Quarteto Futuro", "Olympic Pantheon": "Panteão Olímpico", "Pantheon": "Panteão", "New World Order": "Nova Ordem Mundial", "Black Glove": "Luva Negra", "Third Reich": "Terceiro Reich", "Shadow Cabinet": "Gabinete das Sombras", "Bizarros of Bizarro World": "Mundo Bizarro", "Zodiac": "Zodíaco", "Atlantis": "Atlântida", "Clan Akkaba": "Clã Akkaba", "Clan Askani": "Clã Askani", "Clan Chosen": "Clã Chosen", "Clan Yashida": "Clã Yashida", "Clan Rebellion": "Clã Rebellion", "Xavier Institute": "Instituto Xavier",
          "Doctor Doom": "Doutor Destino", "Dr. Doom": "Doutor Destino", "Captain America": "Capitão América", "Iron Man": "Homem de Ferro", "Daredevil": "Demolidor", "Hawkeye": "Gavião Arqueiro", "Spider-Man": "Homem-Aranha", "The Joker": "Coringa", "Falcon": "Falcão", "Red Skull": "Caveira Vermelha", "Green Goblin": "Duende Verde", "Winter Soldier": "Soldado Invernal", "Nick Fury": "Nick Fury", "Kingpin": "Rei do Crime", "Sabretooth": "Dentes-de-Sabre", "Punisher": "Justiceiro", "Purple Man": "Homem-Púrpura", "Molecule Man": "Homem-Molécula", "Mister Hyde": "Senhor Hyde", "Absorbing Man": "Homem-Absorvente", "Green Arrow": "Arqueiro Verde", "Black Tom Cassidy": "Black Tom Cassidy", "Mandarin": "Mandarim", "Juggernaut": "Fanático", "Ancient One": "Ancião", "Executioner": "Executor", "Sandman": "Homem-Areia", "Living Laser": "Laser Vivo", "Swordsman": "Espadachim", "Hulk": "Hulk", "Scarlet Spider": "Aranha Escarlate"},
    "a ": {"Black Widow": "Viúva Negra", "White Queen": "Rainha Branca", "Black Cat": "Gata Negra", "Black Canary": "Canário Negro", "Poison Ivy": "Hera Venenosa", "Enchantress": "Encantor", "Harley Quinn": "Arlequina", "Apocalypse": "Apocalipse", "Captain Marvel": "Capitã Marvel", "Magneto": "Magneto"},
}.items() for e, p in pares.items()]
EQUIPES.sort(key=lambda t: -len(t[0]))
CONTRACAO = {"os": "dos", "as": "das", "a": "da", "o": "do", "a ": "da", "": "de"}

TERMOS = [
    (r"\bBlack OPS Unit formerly,?", "operações secretas),"), (r"\bunderground\b", "clandestinos"), (r"\bboth incarnations\b", "as duas encarnações"), (r"\bin the Ultraverse\b", "no Ultraverso"), (r"\btemporary partner\b", "parceiro temporário"), (r"\bnew (?=\x00)", "novos "),
    (r"\bfounding member\b", "membro fundador"), (r"\bhonorary member\b", "membro honorário"), (r"\binterim member\b", "membro interino"), (r"\bgenetic member\b", "membro de sangue"),
    (r"\bNew Charles Xavier School member\b", "membro da Nova Escola Charles Xavier"), (r"\bJean Grey School member\b", "membro da Escola Jean Grey"),
    (r"\bfounder and leader\b", "fundador e líder"), (r"\bfounder and founding member\b", "fundador"), (r"\bco-leader\b", "colíder"), (r"\bsquad leader\b", "líder de esquadrão"),
    (r"\bdivision leader\b", "líder de divisão"), (r"\bteacher ?& leader\b", "professor e líder"), (r"\bteacher/advisor\b", "professor e conselheiro"),
    (r"\bfounder\b", "fundador"), (r"\bleader\b", "líder"), (r"\bruler\b", "governante"), (r"\breservist\b", "reservista"), (r"\bReservist\b", "reservista"), (r"\breserve member\b", "membro reserva"), (r"\bReserve member\b", "membro reserva"),
    (r"\bprovisional member\b", "membro provisório"), (r"\bunofficial member\b", "membro não oficial"), (r"\bActive member\b", "membro ativo"), (r"\bcurrent member\b", "membro atual"), (r"\b[Mm]ember\b", "membro"),
    (r"\btrainee\b", "aprendiz"), (r"\bsponsor\b", "patrocinador"), (r"\bassociate\b", "associado"), (r"\bpartner\b", "parceiro"), (r"\bemployer\b", "empregador"), (r"\bemployee\b", "funcionário"), (r"\b[Aa]lly and companion\b", "aliado e companheiro"), (r"\b[Ff]riend and [Aa]lly\b", "amigo e aliado"), (r"\bLong-time ally\b", "aliado de longa data"), (r"\b[Aa]lly\b", "aliado"),
    (r"\bbodyguard\b", "guarda-costas"), (r"\bcompanion to\b", "companheiro de"), (r"\bdisciple\b", "discípulo"), (r"\bservant\b", "servo"), (r"\bminion\b", "lacaio"), (r"\bpawn\b", "peão"), (r"\bdirector\b", "diretor"), (r"\boperative\b", "agente"), (r"\bagent\b", "agente"), (r"\bhead\b", "chefe"), (r"\bfinancier\b", "financiador"), (r"\bmanipulator\b", "manipulador"), (r"\bteacher\b", "professor"), (r"\bInstructor for\b", "instrutor da"), (r"\bstudent\b", "aluno"), (r"\bliaison to\b", "elo com"), (r"\bliaison\b", "elo"), (r"\btutor\b", "tutor"), (r"\bguardian\b", "guardião"),
    (r"\ballied with\b", "aliado de"), (r"\bcurrent CEO\b", "atual presidente"), (r"\bcurrently\b", "atualmente"), (r"\bCurrently\b", "atualmente"), (r"\(current\)", ""), (r"\(Current\)", ""), (r"\bcurrent\b", "atual"), (r"\bstrike team\b", "equipe de ataque"), (r"\bStrike Team\b", "equipe de ataque"),
    (r"\bas a mole\b", "como infiltrado"), (r"\bbrainwashed\b", "sob lavagem cerebral"), (r"\bwhile mind-controlled\b", "sob controle mental"), (r"\bunofficially\b", "extraoficialmente"), (r"\bunofficial\b", "extraoficialmente"), (r"\bsporadically\b", "às vezes"), (r"\bties\b", "ligação"), (r"\breceives costumes and gadgets from her\b", "faz seus trajes e equipamentos"), (r"\breceives aircraft from him\b", "fornece suas aeronaves"), (r"\blong-time friend\b", "amigo de longa data"), (r"\bon-and-off boyfriend\b", "namorado, entre idas e vindas"),
    (r"\bpre-Crisis Earth-2 version\b", "versão da Terra-2, antes da Crise"), (r"\bpre-Crisis as Superboy\b", "antes da Crise, como Superboy"), (r"\bin an alternate future\b", "em um futuro alternativo"), (r"\balternate\b", "alternativo"), (r"\bBlack OPS Unit\b", "operações secretas"), (r"\bCivil War\b", "Guerra Civil"), (r"\bLondon Branch\b", "filial de Londres"), (r"\bLos Angeles branch\b", "filial de Los Angeles"), (r"\bInner Circle\b", "Círculo Interno"), (r"\bGovernment\b", "governo"), (r"\bVillains\b", "vilões"), (r"\bPast\b", "passado"), (r"\bpossibly\b", "possivelmente"), (r"\btemporarily\b", "temporariamente"), (r"\bTeam Wolverine\b", "equipe do Wolverine"), (r"\bTeam Cyclops\b", "equipe do Ciclope"), (r"\bStorm's team\b", "equipe da Tempestade"), (r"\bOsborn's team\b", "equipe do Osborn"), (r"\bOsborn's X-Men\b", "X-Men de Osborn"), (r"\bOsborn's Vingadores\b", "Vingadores de Osborn"), (r"\bOsborn's Cabala\b", "Cabala de Osborn"), (r"\bat death\b", "ao morrer"), (r"\b[Aa]t time of death\b", "ao morrer"), (r"\bas the\b", "como"), (r"\b[Aa]s (?=[A-Z])", "como "), (r" & | and (?=\S)", " e "), (r"\bothers\b", "outros"), (r"\bInc\.", "Inc."), (r"\[citation needed\]|\[3\]", ""),
]

# Textos soltos da base, que não seguem o formato "equipe; equipe". Chave: id do personagem.
AFILIACOES_POR_ID = json.loads((AQUI / "afiliacoes.json").read_text())

FEMININO = [("aventureiro", "aventureira"), ("mercenário", "mercenária"), ("assassino", "assassina"), ("criminoso", "criminosa"), ("professor", "professora"), ("lutador", "lutadora"), ("guerrilheiro", "guerrilheira"), ("caçador", "caçadora"), ("ladrão", "ladra"),
             ("investigador", "investigadora"), ("cientista", "cientista"), ("bioquímico", "bioquímica"), ("advogado", "advogada"), ("fugitivo", "fugitiva"), ("empresário", "empresária"), ("dono", "dona"), ("fundador", "fundadora"), ("diretor", "diretora"), ("cirurgião", "cirurgiã"), ("cantor", "cantora"), ("revolucionário", "revolucionária"), ("guerreiro", "guerreira"), ("músico", "música"), ("médico", "médica"), ("inventor", "inventora"), ("técnico", "técnica"), ("instrutor", "instrutora"), ("pesquisador", "pesquisadora"), ("geneticista", "geneticista"), ("biólogo", "bióloga"), ("botânico", "botânica"), ("arqueólogo", "arqueóloga"), ("antropólogo", "antropóloga"), ("zoólogo", "zoóloga"), ("embaixador", "embaixadora"), ("mágico", "mágica"), ("prisioneiro", "prisioneira"), ("andarilho", "andarilha"), ("mergulhador", "mergulhadora"), ("dançarino", "dançarina"), ("legionário", "legionária"), ("sobrevivente", "sobrevivente"), ("tutor", "tutora"), ("secretário", "secretária"), ("rastreador", "rastreadora"), ("monarca", "monarca"), ("minerador", "mineradora"), ("pacificador", "pacificadora"), ("restaurador", "restauradora"), ("herdeiro", "herdeira"), ("costureiro", "costureira"), ("fotógrafo", "fotógrafa"), ("jardineiro", "jardineira"), ("estagiário", "estagiária"), ("super-herói", "super-heroína"), ("doutor", "doutora"), ("retratista", "retratista"), ("perito", "perita"), ("jogador", "jogadora"), ("engenheiro", "engenheira"), ("inimigo", "inimiga"), ("conquistador", "conquistadora"), ("supervisor", "supervisora"), ("governante", "governante"), ("programador", "programadora"), ("consultor", "consultora"), ("detento", "detenta"), ("mestre", "mestra"), ("protetor", "protetora"), ("rei", "rainha"), ("soldado", "soldado"), ("aluno", "aluna"), ("combatente", "combatente"), ("universitário", "universitária"), ("arauto", "arauto"), ("operário", "operária"), ("mecânico", "mecânica"), ("bombeiro", "bombeira"), ("fuzileiro naval", "fuzileira naval"), ("ator", "atriz"), ("autor", "autora"), ("físico", "física"), ("biofísico", "biofísica"), ("subversivo", "subversiva"), ("mutante", "mutante"), ("funcionário", "funcionária"), ("parceiro", "parceira"), ("aliado", "aliada"), ("servo", "serva"), ("humano", "humana"), ("inumano", "inumana"), ("asgardiano", "asgardiana"), ("kryptoniano", "kryptoniana"), ("alienígena", "alienígena"), ("demônio", "demônia"), ("vampiro", "vampira"), ("eterno", "eterna"), ("deus", "deusa"), ("marciano", "marciana"), ("strontiano", "strontiana"), ("zen-whoberiano", "zen-whoberiana"), ("tamaraneano", "tamaraneana"), ("meta-humano", "meta-humana"), ("humano-kree", "humana-kree"), ("talokiano", "talokiana"), ("criado", "criada"), ("refugiado", "refugiada"), ("editor", "editora"), ("escritor", "escritora"), ("arquiteto", "arquiteta"), ("catador", "catadora"), ("curador temporário", "curadora temporária"), ("pós-graduando", "pós-graduanda"), ("discípulo", "discípula"), ("lacaio", "lacaia"), ("amigo", "amiga")]
ADJETIVOS_FEM = [("profissional paranormal", "profissional paranormal"), ("alterado", "alterada"), ("autônomo", "autônoma"), ("aposentado", "aposentada"), ("regenerado", "regenerada"), ("operative", "operative"), ("substituto", "substituta"), ("eletrônico", "eletrônica"), ("alemão", "alemã"), ("vice-presidente executivo", "vice-presidente executiva"), ("agente secreto", "agente secreta")]


def feminino(texto):
    """Só troca quem a pessoa é ("caçador de"), nunca o complemento ("de mercenários")."""
    for m, f in FEMININO + ADJETIVOS_FEM:
        texto = re.sub(rf"(?<![\w-])(?<!membro )(?<!de )((?:ex-)?){m}(?!\w)", lambda k: k[1] + f, texto)
        texto = re.sub(rf"(?<![\w-])((?:Ex-)?){m.capitalize()}(?!\w)", lambda k: k[1] + f.capitalize(), texto)
        texto = re.sub(rf"(?<!\w)Ex-{m}(?!\w)", "Ex-" + f, texto)
    return texto


def maiuscula(texto):
    return texto[:1].upper() + texto[1:]


def arrumar(texto):
    texto = re.sub(r"\s+", " ", texto).replace(" ,", ",").replace(" ;", ";").replace(",;", ";").replace("()", "")
    texto = re.sub(r"[;,]\s*(?=[;,])", "", texto)
    texto = re.sub(r",(?=[^\W\d])", ", ", texto).strip(" ,;[")
    if not re.search(r"\b\w\.\w\.$", texto):  # Mantém o ponto de siglas como S.H.I.E.L.D.
        texto = texto.rstrip(". ")
    return maiuscula(texto) or None


def lugar(texto):
    if texto in LUGARES_INTEIROS:
        return LUGARES_INTEIROS[texto]
    if len(texto) >= 240:  # A base corta em 255 caracteres, no meio da palavra.
        texto = texto[:max(texto.rfind(";"), texto.rfind(","))]
    texto = re.sub(r"\((?:current)\)\s*", "", texto)
    texto = re.sub(r"[,;.]?\s*\(?\b[Ff]orme(?:r|rl)?y?\b\)?[,;:]?\s*", "; antes ", texto)
    texto = re.sub(r"(; antes [^;]*(?:; (?!antes)[^;]*)*); antes ", r"\1; ", texto)
    texto = re.sub(r"[,;]?\s*\b[Cc]urrently\b\s*", "; atualmente ", texto)
    texto = re.sub(r"\b[Mm]obile\b", "itinerante", texto)
    texto = texto.replace(", off the coast of Scotland", ", na costa da Escócia").replace(" & ", " e ").replace(" and ", " e ")
    usados = []
    for en, pt in LUGARES:
        def guarda(_):
            usados.append(pt)
            return f"\x00{len(usados) - 1}\x01"
        texto = re.sub(rf"(?<![\w']){re.escape(en)}(?!\w)", guarda, texto)
    while "\x00" in texto:
        texto = re.sub("\x00(\\d+)\x01", lambda k: usados[int(k[1])], texto)
    return arrumar(texto)


def equipe(texto):
    """Traduz os nomes conhecidos; o que não tem nome no Brasil fica no original."""
    usados = []
    for en, artigo, pt in EQUIPES:
        def guarda(m):
            usados.append((artigo, pt))
            return f"{'of ' if m[1] else ''}\x00{len(usados) - 1}\x01"
        texto = re.sub(rf"(?<![\w-])(of (?:the |The )?)?(?:[Tt]he )?{re.escape(en)}(?![\w-])", guarda, texto)
    texto = re.sub(r"\bof \x00(\d+)\x01", lambda k: CONTRACAO[usados[int(k[1])][0]] + f" \x00{k[1]}\x01", texto)
    texto = re.sub(r"\((?:[Ff]ormer(?:ly)?)\)\s*", "antes ", texto)
    texto = re.sub(r"\b[Ff]ormer(?=\s+(?!\x00))\s+", "ex-", texto)
    texto = re.sub(r"\b[Ff]orme(?:r|rl|ral)?ly\b:?\s*|\b[Ff]ormer\b\s*", "antes ", texto)
    for padrao, pt in TERMOS:
        texto = re.sub(padrao, pt, texto)
    # "líder of Freehold" vira "líder de"; "Alliance of Free Planets" é nome próprio e fica.
    texto = re.sub(r"(?<=[a-zà-ú)]) of (?:the )?(?=\S)", lambda k: " de " if re.search(r"(?:^|[\s(-])[a-zà-ú][\wà-ú-]*\)?$", texto[:k.start()]) else k[0], texto)
    texto = re.sub(r"(?<![\w.])the (?=[A-Z\x00])", "", texto)
    texto = re.sub("\x00(\\d+)\x01", lambda k: usados[int(k[1])][1], texto)
    for padrao, pt in TERMOS:
        if "'s" in padrao:
            texto = re.sub(padrao, pt, texto)
    return texto


def afiliacao(texto):
    if len(texto) >= 240:
        texto = texto[:max(texto.rfind(";"), texto.rfind(","))]
    return arrumar(equipe(texto))


MESES = dict(January="janeiro", February="fevereiro", March="março", April="abril", May="maio", June="junho", July="julho", August="agosto", September="setembro", October="outubro", November="novembro", December="dezembro",
             Jan="janeiro", Feb="fevereiro", Sept="setembro", Nov="novembro", Spring="primavera", Fall="outono")


def estreia(texto):
    if len(texto) > 200:
        return None
    nomes = "|".join(sorted(MESES, key=len, reverse=True))
    texto = re.sub(rf"\b(January/February|February-March)\b", lambda k: " e ".join(MESES[m] for m in re.split("[/-]", k[1])), texto)
    texto = re.sub(rf"\b({nomes})\.? ?(\d{{1,2}}), ?(\d{{4}})", lambda k: f"{k[2]} de {MESES[k[1]]} de {k[3]}", texto)
    texto = re.sub(rf"(\d) ({nomes}) (\d{{4}})", lambda k: f"{k[1]} de {MESES[k[2]]} de {k[3]}", texto)
    texto = re.sub(rf"\b({nomes})\.?,? ?(\d{{4}})", lambda k: f"{MESES[k[1]]} de {k[2]}", texto)
    texto = re.sub(r"\b[Aa]s (?=[A-Z][\w -]*\))", "como ", texto)
    for en, pt in {"(in furry ape form)": "(na forma de macaco)", "(in current feline form)": "(na forma felina)", "(In shadow)": "(nas sombras)", "(fully)": "(por inteiro)", "(modern)": "(era moderna)", "(cameo)": "(ponta)", "(full)": "(por inteiro)", "(as alien costume)": "(como traje alienígena)",
                   "(behind the scenes)": "(nos bastidores)", "(actual appearance)": "(aparição de fato)", "Current incarnation: ": "Encarnação atual: ", "(first series)": "(primeira série)", "limited series": "minissérie", "(TV Series)": "(série de TV)", "(Movies, 2004)": "(filme, 2004)", "(Movie, 2004)": "(filme, 2004)", "(Novel, 1972)": "(livro, 1972)", "(US)": "(EUA)", "The Incredibles": "Os Incríveis", "The Fly (1986)": "A Mosca (1986)", "The Terminator (1984)": "O Exterminador do Futuro (1984)", "Terminator 3: Rise of the Machines": "O Exterminador do Futuro 3: A Rebelião das Máquinas", "Predator (1987)": "O Predador (1987)", "Alien (1979)": "Alien, o Oitavo Passageiro (1979)",
                   "Raiders of the Lost Ark": "Os Caçadores da Arca Perdida", "Harry Potter and the Philosopher's Stone": "Harry Potter e a Pedra Filosofal", "The Phantom Menace": "A Ameaça Fantasma", "A New Hope": "Uma Nova Esperança", "The Empire Strikes Back": "O Império Contra-Ataca", "The Force Awakens": "O Despertar da Força", "Episode ": "Episódio ", "Star Trek: The Next Generation": "Jornada nas Estrelas: A Nova Geração", "First Blood": "First Blood (Rambo)", "como Dick Grayson and Robin)": "(como Dick Grayson e Robin)", "As Batgirl in": "Como Batgirl em", "As Pitcher-Man in 1954": "Como Pitcher-Man, em 1954", "As Red Tornado:": "Como Tornado Vermelho:", "As Ulthoon:": "Como Ulthoon:"}.items():
        texto = texto.replace(en, pt)
    texto = re.sub(r"\(([^()]*\d{4})\)\(", r"(\1) (", texto)
    return texto.strip(" *") or None


def traduzir(personagens, biografias):
    ocupacoes = {}
    for c in personagens:
        o = c["work"]["occupation"]
        if o and o not in ("-", "null"):
            ocupacoes.setdefault(o, len(ocupacoes))
    linhas = (AQUI / "ocupacoes.txt").read_text().splitlines()
    assert len(linhas) == len(ocupacoes), (len(linhas), len(ocupacoes))

    nomes = json.loads((AQUI / "nomes.json").read_text())
    saida = {}
    for c in personagens:
        mulher = c["appearance"]["gender"] == "Female"
        genero = feminino if mulher else (lambda t: t)
        bruto = {
            "occupation": (c["work"]["occupation"], lambda t: genero(linhas[ocupacoes[t]]) if linhas[ocupacoes[t]] != "-" else None),
            "base": (c["work"]["base"], lugar),
            "affiliation": (c["connections"]["groupAffiliation"], lambda t: AFILIACOES_POR_ID[str(c["id"])] if str(c["id"]) in AFILIACOES_POR_ID else genero(afiliacao(t) or "") or None),
            "placeOfBirth": (c["biography"]["placeOfBirth"], lambda t: genero(lugar(t) or "") or None),
            "race": (c["appearance"]["race"], lambda t: genero(ESPECIES.get(t, t))),
            "firstAppearance": (c["biography"]["firstAppearance"], estreia),
        }
        ficha = {"brazilianName": nomes[str(c["id"])]} if str(c["id"]) in nomes else {}
        for campo, (valor, regra) in bruto.items():
            if valor and valor.strip() not in VAZIOS:
                pt = regra(valor.strip() if campo != "occupation" else valor)
                if pt:
                    ficha[campo] = pt
        bio = biografias.get(str(c["id"]))
        if bio:
            ficha["bio"] = bio
        saida[c["id"]] = ficha
    return saida


if __name__ == "__main__":
    base, bios, destino = sys.argv[1:]
    fichas = traduzir(json.loads(Path(base).read_text()), json.loads(Path(bios).read_text()))
    Path(destino).write_text(json.dumps(fichas, ensure_ascii=False, separators=(",", ":")))
    print(len(fichas), "fichas")
