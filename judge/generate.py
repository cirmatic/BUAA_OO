import random
from Message import Message, RedEnvelopeMessage, ForwardMessage, EmojiMessage

MIN_INT = -2147483648
MAX_INT = 2147483647
person_names = ["NagasakiSoyo", "ChihayaAnon", "KanameRana", "TakamatsuTomori", "ShiinaTaki", "MisumiUika", "TogawaSakiko", "WakabaMutsumi",
                "GotouHitori", "IjichiNijika", "YamadaRyo", "KitaIkuyo", "IseriNina", "KawaragiMomoka", "AnnoSubaru", "EbizukaTomo", "Rupa"]
article_names = ["BocchiTheRock!"]
account_names = ["It'sMYGO!!!!!", "AveMujica", "KessokuBand", "TogenashiTogeari"]

person_ids = []
acquaintance_ids = {} # {person_id : person_ids}
values = {} # {person_id : {person_id : value} ｝
tags_of_person = {} # {person_id : tag_ids}
persons_of_tag = {} # {tag_id : person_ids}

# hw10
account_ids = {} # {account ： [followers]}
article_ids = [] # [articles]
owner_ids = {} # {owner : [account_ids]}
articles_of_account = {}

# hw11
history_messages = []
messages = {} # 所有messages || id : message
emojiHeat = {} # emojiId : emojiHeat
emojiMessages_ids = {} # emojiId : messageIds
articles_of_person = {} # person : receivedArticles
global ITERATION

add_op = ["ap", "ar", "at", "att", "ln"]
del_op = ["mr", "dt", "dft"]
check_op = ["qv", "qci", "qts", "qtav", "qba"]

def ap():
    if (random.randint(1, 10) == 1 and len(person_ids) > 0):
        id = random.sample(person_ids, 1)[0]
    else:
        id = random.randint(MIN_INT, MAX_INT)
        person_ids.append(id)

    name = random.sample(person_names, 1)[0]
    age = random.randint(1, 200)

    if id not in acquaintance_ids:
        acquaintance_ids.update({id: []})
        values.update({id: {}})

    if id not in tags_of_person:
        tags_of_person.update({id: []})

    return "ap" + " " + str(id) + " " + name + " " + str(age)

def ar():
    if (random.randint(1, 20) > 1) and len(person_ids) > 0:
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 20) > 1) and len(person_ids) > 0:
        id2 = random.sample(person_ids, 1)[0]
    else:
        id2 = random.randint(MIN_INT, MAX_INT)

    value = random.randint(1, 200)

    # 维护acquaintance
    if id1 in person_ids and id2 in person_ids:
        acquaintance_ids.get(id1).append(id2)
        acquaintance_ids.get(id2).append(id1)
        values.get(id1).update({id2 : value})
        values.get(id2).update({id1 : value})

    return "ar" + " " + str(id1) + " "+ str(id2) + " " + str(value)

def at():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)
    if ((random.randint(1, 10) == 1) and (person_id in tags_of_person)
            and len(tags_of_person.get(person_id)) > 0):
        tag_id = random.sample(tags_of_person.get(person_id), 1)[0]
    else:
        tag_id = random.randint(MIN_INT, MAX_INT)
        if person_id not in tags_of_person:
            tags_of_person.update({person_id: [tag_id]})
        else:
            tags_of_person.get(person_id).append(tag_id)

    # 创建tag的persons
    if person_id in person_ids and person_id in tags_of_person and tag_id not in tags_of_person.get(person_id) and tag_id not in persons_of_tag:
        persons_of_tag.update({tag_id: []})

    return "at" + " " + str(person_id) + " " + str(tag_id)

def att():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id1 = random.sample(person_ids, 1)[0]
    else:
        person_id1 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        if (random.randint(1, 10) > 1) and person_id1 in acquaintance_ids and len(acquaintance_ids.get(person_id1)) > 0:
            person_id2 = random.sample(acquaintance_ids.get(person_id1), 1)[0]
        else:
            person_id2 = random.sample(person_ids, 1)[0]
    else:
        person_id2 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1 and (person_id2 in tags_of_person)
            and len(tags_of_person[person_id2]) > 0):
        tag_id = random.sample(tags_of_person[person_id2], 1)[0]
    else:
        tag_id = random.randint(MIN_INT, MAX_INT)

    # 维护tag
    if person_id1 in person_ids and person_id2 in person_ids and person_id2 in tags_of_person and tag_id in tags_of_person.get(person_id2):
        if tag_id in persons_of_tag:
            persons_of_tag.get(tag_id).append(person_id1)
        else:
            persons_of_tag.update({tag_id: [person_id1]})

    return "att" + " " + str(person_id1) + " " + str(person_id2) + " " + str(tag_id)

def genPersonOp(n):
    commands = []
    # add person
    for i in range(n * 5 // 30):
        commands.append(ap())
    # add relation
    for i in range(n * 25 // 30):
        commands.append(ar())
    return commands

def genAddOp(n):
    commands = []
    # add tag
    for i in range(n * 14 // 200):
        commands.append(at())
    # add person to tag
    for i in range(n * 100 // 200):
        commands.append(att())
    # add account
    for i in range(n * 1 // 200):
        commands.append(coa())
    # add follower to account
    for i in range(n * 30 // 200):
        commands.append(foa())
    # add article
    for i in range(n * 6 // 200):
        commands.append(ca())
    # store_emoji
    for i in range(n * 1 // 200):
        commands.append(sei())
    # add message
    for i in range(n * 3 // 200):
        commands.append(am())
    # add re_message
    for i in range(n * 15 // 200):
        commands.append(arem())
    # add emoji_message
    for i in range(n * 15 // 200):
        commands.append(aem())
    # add forward_message
    for i in range(n * 15 // 200):
        commands.append(afm())

    return commands

# del_op = ["mr", "dt", "dft"]
def mr():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id1 = random.sample(person_ids, 1)[0]
    else:
        person_id1 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        if (random.randint(1, 10) > 1) and person_id1 in acquaintance_ids and len(acquaintance_ids.get(person_id1)) > 0:
            person_id2 = random.sample(acquaintance_ids.get(person_id1), 1)[0]
        else:
            person_id2 = random.sample(person_ids, 1)[0]
    else:
        person_id2 = random.randint(MIN_INT, MAX_INT)

    m_value = random.randint(-200, 200)

    # 维护acquaintance
    if person_id1 in person_ids and person_id2 in person_ids and person_id2 in acquaintance_ids.get(person_id1):
        ori_value = values.get(person_id1).get(person_id2)
        if not ori_value is None:
            if ori_value + m_value <= 0:
                (values.get(person_id1).pop(person_id2, '1: pop_null_in_mr'))
                (values.get(person_id2).pop(person_id1, '2: pop_null_in_mr'))
                acquaintance_ids.get(person_id1).remove(person_id2)
                acquaintance_ids.get(person_id2).remove(person_id1)

                for tag_id in tags_of_person.get(person_id1):
                    if tag_id in persons_of_tag and person_id2 in persons_of_tag.get(tag_id):
                        persons_of_tag.get(tag_id).remove(person_id2)
                for tag_id in tags_of_person.get(person_id2):
                    if tag_id in persons_of_tag and person_id1 in persons_of_tag.get(tag_id):
                        persons_of_tag.get(tag_id).remove(person_id1)
            else:
                values.get(person_id1).update({person_id2: m_value + ori_value})
                values.get(person_id2).update({person_id1: m_value + ori_value})


    return "mr" + " " + str(person_id1) + " " + str(person_id2) + " " + str(m_value)

def dt():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and (person_id in tags_of_person) and len(tags_of_person.get(person_id)) > 0:
        tag_id = random.sample(tags_of_person.get(person_id), 1)[0]
    else:
        tag_id = random.randint(MIN_INT, MAX_INT)

    if person_id in person_ids and person_id in tags_of_person and tag_id in tags_of_person.get(person_id):
        tags_of_person.get(person_id).remove(tag_id)

    return "dt" + " " + str(person_id) + " " + str(tag_id)

def dft():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id2 = random.sample(person_ids, 1)[0]
    else:
        person_id2 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        if (random.randint(1, 10) > 1) and (person_id2 in tags_of_person) and len(tags_of_person.get(person_id2)) > 0:
            tag_id = random.sample(tags_of_person.get(person_id2), 1)[0]
            if tag_id in persons_of_tag and len(persons_of_tag.get(tag_id)) > 0:
                person_id1 = random.sample(persons_of_tag.get(tag_id), 1)[0]
            else:
                person_id1 = random.sample(person_ids, 1)[0]
        else:
            person_id1 = random.sample(person_ids, 1)[0]
    else:
        person_id1 = random.randint(MIN_INT, MAX_INT)

    if (random.randint(1, 10) > 1) and (person_id2 in tags_of_person) and len(tags_of_person.get(person_id2)) > 0:
        tag_id = random.sample(tags_of_person.get(person_id2), 1)[0]
    else:
        tag_id = random.randint(MIN_INT, MAX_INT)

    if (person_id1 in person_ids and person_id2 in person_ids and tag_id in tags_of_person.get(person_id2)
            and tag_id in persons_of_tag and person_id1 in persons_of_tag.get(tag_id)):
        persons_of_tag.get(tag_id).remove(person_id1)

    return "dft" + " " + str(person_id1) + " " + str(person_id2) + " " + str(tag_id)

def genDelOp(n):
    commands = []
    for i in range(n):
        idx = random.randint(1, 3)
        if idx == 1:
            commands.append(mr())
        elif idx == 2:
            commands.append(dt())
        elif idx == 3:
            commands.append(dft())
    return commands

# check_op = ["qv", "qci", "qts", "qtav", "qba"]

def qv():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        id2 = random.sample(person_ids, 1)[0]
    else:
        id2 = random.randint(MIN_INT, MAX_INT)

    return "qv" + " " + str(id1) + " " + str(id2)

def qci():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        id2 = random.sample(person_ids, 1)[0]
    else:
        id2 = random.randint(MIN_INT, MAX_INT)

    return "qci" + " " + str(id1) + " " + str(id2)

def qtav():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and person_id in tags_of_person and len(tags_of_person.get(person_id)) > 0:
        tag_id = random.sample(tags_of_person.get(person_id), 1)[0]
    else:
        tag_id = random.randint(MIN_INT, MAX_INT)

    return "qtav" + " " + str(person_id) + " " + str(tag_id)

def qts():
    return "qts"

def qba():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        id = random.sample(person_ids, 1)[0]
    else:
        id = random.randint(MIN_INT, MAX_INT)

    return "qba" + " " + str(id)

def genCheckOp(n):
    commands = []
    for i in range(n):
        idx = random.randint(1, 5)
        if idx == 1:
            commands.append(qv())
        elif idx == 2:
            commands.append(qci())
        elif idx == 3:
            commands.append(qts())
        elif idx == 4:
            commands.append(qtav())
        elif idx == 5:
            commands.append(qba())
    return commands

def genLoadNetwork(nodes_number):
    commands = []
    line = ""
    commands.append(f"ln {nodes_number}")

    for i in range(nodes_number):
        line += f"{i} "
        person_ids.append(i)

        if i not in acquaintance_ids:
            acquaintance_ids.update({i: []})
            values.update({i: {}})

        if i not in tags_of_person:
            tags_of_person.update({i: []})
    commands.append(line)
    line = ""

    for i in range(nodes_number):
        line += f"YanamiAnna "
    commands.append(line)
    line = ""

    for i in range(nodes_number):
        line += f"16 "
    commands.append(line)
    line = ""

    for i in range(nodes_number - 1):
        for j in range(i + 1):
            line += f"{random.randint(0, 200)} "
        commands.append(line)
        line = ""
    return commands

'''
    hw10 commands
'''

def coa():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) == 1) and len(account_ids) > 0:
        account_id = random.sample(list(account_ids.keys()), 1)[0]
    else:
        account_id = random.randint(MIN_INT, MAX_INT)
    account_name = random.sample(account_names, 1)[0]

    if person_id in person_ids and account_id not in account_ids:
        account_ids.update({account_id : []})
        owner_ids.update({person_id : [account_id]})

    return "coa" + " " + str(person_id) + " " + str(account_id) + " " + str(account_name)

def doa():
    if (random.randint(1, 10) > 10) and len(owner_ids) > 0:
        person_id = random.sample(list(owner_ids.keys()), 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and person_id in owner_ids \
            and len(owner_ids[person_id]) > 0:
        account_id = random.sample(owner_ids[person_id], 1)[0]
    elif random.randint(1, 5) > 1 and len(account_ids) > 0: # no permission
        account_id = random.sample(list(account_ids.keys()), 1)[0]
    else:
        account_id = random.randint(MIN_INT, MAX_INT)

    if person_id in owner_ids and account_id in owner_ids[person_id]:
        owner_ids[person_id].remove(account_id)
        account_ids.pop(account_id)

    return "doa" + " " + str(person_id) + " " + str(account_id)

def ca():
    if (random.randint(1, 10) > 1) and len(account_ids) > 0:
        account_id = random.sample(list(account_ids.keys()), 1)[0]
    else: # account not found
        account_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and account_id in account_ids and len(account_ids[account_id]) > 0:
        person_id = random.sample(account_ids[account_id], 1)[0]
    elif (random.randint(1, 5) > 1) and len(person_ids) > 0: # follower permission
        person_id = random.sample(person_ids, 1)[0]
    else: # personId not found
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) == 1) and (len(article_ids) > 0): # article exists
        article_id = random.sample(article_ids, 1)[0]
    else:
        article_id = random.randint(MIN_INT, MAX_INT)

    if account_id in account_ids and person_id in account_ids[account_id] \
        and article_id not in article_ids:
        article_ids.append(article_id)
        if account_id in articles_of_account:
            articles_of_account[account_id].append(article_id)
        else:
            articles_of_account.update({account_id : [article_id]})
        for person in account_ids[account_id]:
            if person in articles_of_person:
                articles_of_person[person].append(article_id)
            else:
                articles_of_person.update({person: [article_id]})

    return ("ca" + " " + str(person_id) + " " + str(account_id) + " "
            + str(article_id) + " " + random.sample(article_names, 1)[0])


def da():
    if (random.randint(1, 10) > 1) and  len(owner_ids) > 0:
        person_id = random.sample(list(owner_ids.keys()), 1)[0]
    elif (random.randint(1, 5) > 1 and len(person_ids) > 0): # permission
        person_id = random.sample(person_ids, 1)[0]
    else: # person not found
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and person_id in owner_ids and len(owner_ids[person_id]) > 0:
        account_id = random.sample(owner_ids[person_id], 1)[0]
    else: # account not found
        account_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and account_id in articles_of_account and len(articles_of_account[account_id]) > 0:
        article_id = random.sample(articles_of_account[account_id], 1)[0]
    elif random.randint(0, 1) == 1 and len(article_ids) > 0: # article not found
        article_id = random.sample(article_ids, 1)[0]
    else:
        article_id = random.randint(MIN_INT, MAX_INT)

    if account_id in account_ids and person_id in person_ids and account_id in owner_ids[person_id] \
        and account_id in articles_of_account and article_id in articles_of_account[account_id]:
        articles_of_account[account_id].remove(article_id)
        for person in account_ids[account_id]:
            if person in articles_of_person:
                articles_of_person.update({person : [elem for elem in articles_of_person[person] if elem != article_id]})

    return "da" + " " + str(person_id) + " " + str(account_id) + " " + str(article_id)

def foa():
    if (random.randint(1, 10) > 1) and len(account_ids) > 0:
        account_id = random.sample(list(account_ids.keys()), 1)[0]
    else: # account not found
        account_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    elif (random.randint(1, 5) > 1 and account_id in account_ids
          and len(account_ids[account_id]) > 0): # person exists
        person_id = random.sample(account_ids[account_id], 1)[0]
    else: # person not found
        person_id = random.randint(MIN_INT, MAX_INT)

    if account_id in account_ids and person_id in person_ids \
        and person_id not in account_ids[account_id]:
        account_ids[account_id].append(person_id)

    return "foa" + " " + str(person_id) + " " + str(account_id)

def qsp():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id1 = random.sample(person_ids, 1)[0]
    else: # person not found
        person_id1 = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id2 = random.sample(person_ids, 1)[0]
    elif (random.randint(1, 5) > 2): # id1 == id2
        person_id2 = person_id1
    else: # person not found
        person_id2 = random.randint(MIN_INT, MAX_INT)

    return "qsp" + " " + str(person_id1) + " " + str(person_id2)

def qbc():
    if (random.randint(1, 10) > 1) and len(account_ids) > 0:
        account_id = random.sample(list(account_ids.keys()), 1)[0]
    else: # account not found
        account_id = random.randint(MIN_INT, MAX_INT)

    return "qbc" + " " + str(account_id)

def qra():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else: # person not found
        person_id = random.randint(MIN_INT, MAX_INT)

    return "qra" + " " + str(person_id)

def qtvs():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else: # person not found
        person_id = random.randint(MIN_INT, MAX_INT)
    if (random.randint(1, 10) > 1) and person_id in tags_of_person \
            and len(tags_of_person[person_id]) > 0:
        tag_id = random.sample(tags_of_person[person_id], 1)[0]
    else: # tag not found
        tag_id = random.randint(MIN_INT, MAX_INT)

    return "qtvs" + " " + str(person_id) + " " + str(tag_id)

def qcs():
    return "qcs"

'''
    hw11 commands
'''

def getId2(type_kind, id1):
    if type_kind == 0:
        if (random.randint(1, 10) > 1) and id1 in acquaintance_ids and len(acquaintance_ids[id1]) > 0:
            id2 = random.sample(acquaintance_ids[id1], 1)[0]
        elif random.randint(0, 1) == 1 and len(person_ids) > 0:
            id2 = random.sample(person_ids, 1)[0]
        else:
            id2 = id1
    else:
        if (random.randint(1, 10) > 1) and id1 in tags_of_person and len(tags_of_person[id1]) > 0:
            id2 = random.sample(tags_of_person[id1], 1)[0]
        elif len(persons_of_tag.keys()) > 0:
            id2 = random.sample(list(persons_of_tag.keys()), 1)[0]
        else:
            id2 = random.randint(MIN_INT, MAX_INT)
    return id2

def am():
    message_id = random.randint(MIN_INT, MAX_INT)
    while message_id in history_messages:
        message_id = random.randint(MIN_INT, MAX_INT)
    social_value = random.randint(-1000, 1000)
    type_kind = random.randint(0, 1)

    if len(person_ids) > 0 :
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)

    id2 = getId2(type_kind, id1)

    if type_kind == 0 and message_id not in messages and id1 != id2:
        messages.update({message_id: Message(message_id, social_value, message_person1=id1, message_person2=id2)})
        history_messages.append(message_id)
    elif type_kind == 1 and message_id not in messages:
        messages.update({message_id: Message(message_id, social_value, message_person1=id1, message_tag=id2)})
        history_messages.append(message_id)

    return "am" + " " + str(message_id) + " " + str(social_value) + " " \
            + str(type_kind) + " " + str(id1) + " " + str(id2)

def arem():
    message_id = random.randint(MIN_INT, MAX_INT)
    while message_id in history_messages:
        message_id = random.randint(MIN_INT, MAX_INT)
    money = random.randint(0, 200)
    type_kind = random.randint(0, 1)
    if len(person_ids) > 0:
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)

    id2 = getId2(type_kind, id1)

    if type_kind == 0 and message_id not in messages and id1 != id2:
        messages.update({message_id: RedEnvelopeMessage(message_id, money, message_person1=id1, message_person2=id2)})
        history_messages.append(message_id)
    elif type_kind == 1 and message_id not in messages:
        messages.update({message_id: RedEnvelopeMessage(message_id, money, message_person1=id1, message_tag=id2)})
        history_messages.append(message_id)

    return "arem" + " " + str(message_id) + " " + str(money) + " " \
        + str(type_kind) + " " + str(id1) + " " + str(id2)

def afm():
    message_id = random.randint(MIN_INT, MAX_INT)
    while message_id in history_messages:
        message_id = random.randint(MIN_INT, MAX_INT)

    if len(person_ids) > 0:
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)

    if (random.randint(1, 10) > 1) and len(article_ids) > 0 and id1 in articles_of_person \
            and len(articles_of_person[id1]) > 0:
        article_id = random.sample(articles_of_person[id1], 1)[0]
    elif (random.randint(0, 1) == 1) and len(article_ids) > 0: # person not has article
        article_id = random.sample(article_ids, 1)[0]
    else: # network not has article
        article_id = random.randint(MIN_INT, MAX_INT)

    type_kind = random.randint(0, 1)

    id2 = getId2(type_kind, id1)

    if article_id in article_ids and id1 in articles_of_person and article_id in articles_of_person[id1]:
        if type_kind == 0 and message_id not in messages and id1 != id2:
            messages.update({message_id: ForwardMessage(message_id, article_id, message_person1=id1, message_person2=id2)})
            history_messages.append(message_id)
        elif type_kind == 1 and message_id not in messages:
            messages.update({message_id: ForwardMessage(message_id, article_id, message_person1=id1, message_tag=id2)})
            history_messages.append(message_id)

    return "afm" + " " + str(message_id) + " " + str(article_id) + " " \
        + str(type_kind) + " " + str(id1) + " " + str(id2)

def aem():
    message_id = random.randint(MIN_INT, MAX_INT)
    while message_id in history_messages:
        message_id = random.randint(MIN_INT, MAX_INT)

    if len(person_ids) > 0:
        id1 = random.sample(person_ids, 1)[0]
    else:
        id1 = random.randint(MIN_INT, MAX_INT)

    if (random.randint(1, 10) > 1) and len(emojiHeat) > 0:
        emoji_id = random.sample(list(emojiHeat.keys()), 1)[0]
    else:
        emoji_id = random.randint(MIN_INT, MAX_INT)

    type_kind = random.randint(0, 1)

    id2 = getId2(type_kind, id1)

    if emoji_id in emojiHeat:
        if type_kind == 0 and message_id not in messages and id1 != id2:
            messages.update({message_id: EmojiMessage(message_id, emoji_id, message_person1=id1, message_person2=id2)})
            if emoji_id in emojiMessages_ids:
                emojiMessages_ids[emoji_id].append(message_id)
            else:
                emojiMessages_ids.update({emoji_id: [message_id]})
            history_messages.append(message_id)
        elif type_kind == 1 and message_id not in messages:
            messages.update({message_id: EmojiMessage(message_id, emoji_id, message_person1=id1, message_tag=id2)})
            if emoji_id in emojiMessages_ids:
                emojiMessages_ids[emoji_id].append(message_id)
            else:
                emojiMessages_ids.update({emoji_id: [message_id]})
            history_messages.append(message_id)

    return "aem" + " " + str(message_id) + " " + str(emoji_id) + " " \
        + str(type_kind) + " " + str(id1) + " " + str(id2)

def sm():
    if (random.randint(1, 10) > 1) and len(messages) > 0:
        message_id = random.sample(list(messages.keys()), 1)[0]
    else:
        message_id = random.randint(MIN_INT, MAX_INT)

    if message_id in messages:
        sent_message = messages[message_id]
        type_kind = sent_message.get_type()
        id1 = sent_message.get_person1()
        if type_kind == 0:
            id2 = sent_message.get_person2()
            if id1 in acquaintance_ids and id2 in acquaintance_ids[id1]:
                if isinstance(sent_message, ForwardMessage):
                    send_ForwardMessege(id2, sent_message)
                elif isinstance(sent_message, EmojiMessage):
                    send_EmojiMessage(sent_message)
                messages.pop(message_id)
        else:
            id2 = sent_message.get_tag()
            if id1 in tags_of_person and id2 in tags_of_person[id1]:
                if isinstance(sent_message, ForwardMessage) and id2 in persons_of_tag:
                    for personId in persons_of_tag[id2]:
                        send_ForwardMessege(personId, sent_message)
                elif isinstance(sent_message, EmojiMessage):
                    send_EmojiMessage(sent_message)
                messages.pop(message_id)

    return "sm" + " " + str(message_id)

def send_ForwardMessege(id2, sent_message):
    if id2 in articles_of_person:
        articles_of_person[id2].append(sent_message.get_article_id())
    else:
        articles_of_person[id2] = [sent_message.get_article_id()]

def send_EmojiMessage(sent_message):
    emojiId = sent_message.get_emoji_id()
    emojiHeat.update({emojiId: emojiHeat.get(emojiId) + 1})
    emojiMessages_ids[emojiId].remove(sent_message.get_id())
    if len(emojiMessages_ids[emojiId]) == 0:
        del emojiMessages_ids[emojiId]

    global ITERATION
    ITERATION += 1

def sei():
    if (random.randint(1, 10) == 1) and len(emojiHeat) > 0:
        emoji_id = random.sample(list(emojiHeat.keys()), 1)[0]
    else:
        emoji_id = random.randint(MIN_INT, MAX_INT)

    if emoji_id not in emojiHeat:
        emojiHeat[emoji_id] = 0

    return "sei" + " " + str(emoji_id)

def dce():
    limit = ITERATION // 35 + random.randint(0, 2) - 1

    for emoji_id in list(emojiHeat.keys()):
        if emojiHeat.get(emoji_id) < limit:
            emojiHeat.pop(emoji_id)

            if emoji_id in emojiMessages_ids:
                for message_id in emojiMessages_ids[emoji_id]:
                    messages.pop(message_id)
                emojiMessages_ids.pop(emoji_id)

    return "dce" + " " + str(limit)

def qsv():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)

    return "qsv" + " " + str(person_id)

def qrm():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)

    return "qrm" + " " + str(person_id)

def qp():
    if (random.randint(1, 10) > 1) and len(emojiHeat) > 0:
        emoji_id = random.sample(list(emojiHeat.keys()), 1)[0]
    else:
        emoji_id = random.randint(MIN_INT, MAX_INT)

    return "qp" + " " + str(emoji_id)

def qm():
    if (random.randint(1, 10) > 1) and len(person_ids) > 0:
        person_id = random.sample(person_ids, 1)[0]
    else:
        person_id = random.randint(MIN_INT, MAX_INT)

    return "qm" + " " + str(person_id)

def genRandom(iter):
    commands = []
    for _ in range(iter):
        idx = random.randint(1, 39)
        emoji_p = random.randint(1, 10)
        account_p = random.randint(1, 3)
        if idx == 1:
            commands.append(ap())
        elif idx == 2:
            commands.append(ar())
        elif idx == 3:
            commands.append(at())
        elif idx == 4:
            commands.append(att())
        elif idx == 5:
            commands.append(mr())
        elif idx == 6:
            commands.append(dt())
        elif idx == 7:
            commands.append(dft())
        elif idx == 8:
            commands.append(qv())
        elif idx == 9:
            commands.append(qci())
        elif idx == 10:
            commands.append(qts())
        elif idx == 11:
            commands.append(qtav())
        elif idx == 12:
            commands.append(qba())
        # hw10
        elif idx == 13 and (account_p == 1 or account_p == 2):
            commands.append(coa())
        elif idx == 14 and account_p == 1:
            commands.append(doa())
        elif idx == 15:
            commands.append(ca())
        elif idx == 16:
            commands.append(da())
        elif idx == 17:
            commands.append(foa())
        elif idx == 18:
            commands.append(qsp())
        elif idx == 19:
            commands.append(qbc())
        elif idx == 20:
            commands.append(qra())
        elif idx == 21:
            commands.append(qtvs())
        elif idx == 22:
            commands.append(qcs())
        # hw11
        elif idx == 23:
            commands.append(am())
        elif idx == 24:
            commands.append(arem())
        elif idx == 25:
            commands.append(afm())
        elif idx == 26:
            commands.append(aem())
        elif idx == 27 or idx >= 34:
            commands.append(sm())
        elif idx == 28 and emoji_p == 1:
            commands.append(sei())
        elif idx == 29:
            commands.append(dce())
        elif idx == 30:
            commands.append(qsv())
        elif idx == 31:
            commands.append(qrm())
        elif idx == 32:
            commands.append(qp())
        elif idx == 33:
            commands.append(qm())
        else:
            commands.append(att())
    return commands

def clear_all_variant():
    person_ids.clear()
    acquaintance_ids.clear()
    values.clear()
    tags_of_person.clear()
    persons_of_tag.clear()

    # hw10
    account_ids.clear()
    article_ids.clear()
    owner_ids.clear()

    # hw11
    history_messages.clear()
    messages.clear()
    emojiHeat.clear()
    emojiMessages_ids.clear()
    articles_of_person.clear()
    global ITERATION
    ITERATION = 0

def genData(type, node_number):
    clear_all_variant()

    commands = []
    ln = False
    if type == "hack":
        if random.randint(1, 2) == 1:
            commands.extend(genRandom(200))
            commands.extend(genPersonOp(240))
            commands.extend(genAddOp(860))
            commands.extend(genRandom(1699))
        else:
            commands.extend(genLoadNetwork(node_number))
            commands.extend(genAddOp(800))
            commands.extend(genRandom(2198))
            ln = True
    elif type == "test":
        if random.randint(1, 2) == 1:
            commands.extend(genRandom(1000))
            commands.extend(genPersonOp(480))
            commands.extend(genAddOp(6000))
            commands.extend(genRandom(10000))
        else:
            commands.extend(genLoadNetwork(node_number))
            commands.extend(genAddOp(7000))
            commands.extend(genRandom(10000))
            ln = True

    return commands, ln