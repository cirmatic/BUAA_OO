import random

INT = 2147483647
floors = ["B4", "B3", "B2", "B1", "F1", "F2", "F3", "F4", "F5", "F6", "F7"]
sche_update_floors = ["B2", "B1", "F1", "F2", "F3", "F4", "F5"]
elevators = [1, 2, 3, 4, 5, 6]
temp_speeds = [0.2, 0.3, 0.4, 0.5]

def genData(type):
    data = []
    passengers = {}
    sche_update_time = {elevator_id : -8.0 for elevator_id in range(1, 7)}
    person_num = 0
    sche_num = 0
    update_num = 0
    sche_count = {elevator_id : 0 for elevator_id in range(1, 7)}

    update_sum = 3

    if type == "hack":
        person_sum = random.randint(60, 61)
        sche_sum = 6

        # [时间戳]SCHE-电梯id-临时运行速度-目标楼层
        elevator_ids_sche = random.sample([1, 2, 3, 4, 5, 6], sche_sum)
        speeds_temp = [random.sample(temp_speeds, 1) for _ in range(sche_sum)]
        target_floors = [random.choice(sche_update_floors) for _ in range(sche_sum)]
        sche_reqs = [f"SCHE-{elevator_id_sche}-{temp_speed}-{target_floor}"
                     for elevator_id_sche, temp_speed, target_floor
                     in zip(elevator_ids_sche, [x[0] for x in speeds_temp], target_floors)]


        times = sorted([1 + 49 * random.random() for _ in range(person_sum + sche_sum + update_sum)])

    elif type == "test":
        person_sum = random.randint(80, 100)
        sche_sum = 13

        # [时间戳]SCHE-电梯id-临时运行速度-目标楼层
        elevator_ids_sche = [random.randint(1, 6) for _ in range(sche_sum)]
        speeds_temp = [random.sample(temp_speeds, 1) for _ in range(sche_sum)]
        target_floors = [random.choice(sche_update_floors) for _ in range(sche_sum)]
        sche_reqs = [f"SCHE-{elevator_id_sche}-{temp_speed}-{target_floor}"
                     for elevator_id_sche, temp_speed, target_floor
                     in zip(elevator_ids_sche, [x[0] for x in speeds_temp], target_floors)]

        times = sorted([1 + 70 * random.random() for _ in range(person_sum + sche_sum + update_sum)])

    else:
        print("Invalid mode")
        return data, passengers

    # 计算各个电梯sche次数
    for id in elevator_ids_sche:
        sche_count.update({id : sche_count[id] + 1})

    # [时间戳]UPDATE-A电梯ID-B电梯ID-目标楼层
    elevator_ids_update = []
    for _ in range(update_sum):
        update_elevator = random.sample(elevators, 2)
        elevator_ids_update.append(update_elevator)
        for x in update_elevator:
            elevators.remove(x)

    update_target_floors = [random.choice(sche_update_floors) for _ in range(update_sum)]
    update_reqs = [f"UPDATE-{elevator_A}-{elevator_B}-{target_floor}"
                   for elevator_A, elevator_B, target_floor
                   in zip([x[0] for x in elevator_ids_update], [x[1] for x in elevator_ids_update], update_target_floors)]


    # [时间戳]乘客id-PRI-优先级指数-FROM-起点层-TO-终点层
    person_ids = random.sample(range(1, INT), person_sum)
    priorities = [random.randint(1, 100) for _ in range(person_sum)]
    fromto = [random.sample(floors, 2) for _ in range(person_sum)]
    person_reqs = [f"{person_id}-PRI-{priority}-FROM-{fromfl}-TO-{tofl}" \
                   for person_id, priority, fromfl, tofl \
                   in zip(person_ids, priorities, [x[0] for x in fromto], [x[1] for x in fromto])]

    # data
    for i in range(len(times)):
        random_number = random.randint(1, 6)
        if random_number >= 6 and sche_num < sche_sum and times[i] - float(sche_update_time[elevator_ids_sche[sche_num]]) >= 8.0:
            data.append(f"[{times[i]:.1f}]" + sche_reqs[sche_num])
            sche_update_time.update({elevator_ids_sche[sche_num]: times[i]})
            sche_count.update({elevator_ids_sche[sche_num] : sche_count[elevator_ids_sche[sche_num]] - 1})
            sche_num += 1
        elif random_number >= 2 and update_num < update_sum and times[i] - float(sche_update_time[elevator_ids_update[update_num][0]]) >= 8.0  \
            and times[i] - float(sche_update_time[elevator_ids_update[update_num][1]]) >= 8.0 \
            and sche_count[elevator_ids_update[update_num][0]] == 0 and sche_count[elevator_ids_update[update_num][1]] == 0:
            data.append(f"[{times[i]:.1f}]" + update_reqs[update_num])
            sche_update_time.update({elevator_ids_update[update_num][0]: times[i]})
            sche_update_time.update({elevator_ids_update[update_num][1]: times[i]})
            update_num += 1
        elif person_num < person_sum:
            data.append(f"[{times[i]:.1f}]" + person_reqs[person_num])
            person_num += 1

    passenger_infos = [{"from": fromFloor, "to": toFloor, "priority": priority}
                       for fromFloor, toFloor, priority
                       in zip([x[0] for x in fromto], [x[1] for x in fromto], priorities)]
    passengers = {person_id: info for person_id, info in zip(person_ids, passenger_infos)}

    return data, passengers
#
# data, passengers = genData("test")
# with open("data", "w") as f:
#     print(data, file=f)