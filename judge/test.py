import random
account_names = ["It'sMYGO!!!!!", "AveMujica", "KessokuBand", "TogenashiTogeari"]
articles = []
person_names = ["NagasakiSoyo", "ChihayaAnon", "KanameRana", "TakamatsuTomori", "ShiinaTaki", "MisumiUika", "TogawaSakiko", "WakabaMutsumi",
                "GotouHitori", "IjichiNijika", "YamadaRyo", "KitaIkuyo", "IseriNina", "KawaragiMomoka", "AnnoSubaru", "EbizukaTomo", "Rupa"]

with open("hand", "w") as f:
    print("ln 100", file=f)
    for i in range(100):
        print(f"{i}", end=" ", file=f)
    print("", file=f)
    for i in range(100):
        print("YanamiAnna", end=" ", file=f)
    print("", file=f)
    for i in range(100):
        print(f"{16}", end=" ", file=f)
    print("",file=f)
    for i in range(99):
        for j in range(i + 1):
            print(f"100", end=" ", file=f)
        print("", file=f)

    # add tag
    # print("at 99 99", file=f)

    # for i in range(2899):
    #     print("qtvs 99 99", file=f)
    for i in range(100, 700):
        print(f"ap {i} {random.sample(person_names, 1)[0]} 16", file=f)

    # create account
    print(f"coa 1 1 {random.sample(account_names, 1)[0]}", file=f)

    # add person to account
    for i in range(700):
        print(f"foa {i} 1", file=f)

    # ca
    for i in range(1098):
        id = random.randint(-100000, 100000)
        print(f"ca {random.randint(0, 99)} 1 {id} BocchiTheRock!", file=f)
        articles.append(id)

    # ca
    for i in range(600):
        id = random.sample(articles, 1)[0]
        print(f"da 1 1 {id}", file=f)
        articles.remove(id)