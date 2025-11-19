import re
import os
import math

from fsspec.utils import update_storage_options

floors = {"B4" : -4, "B3" : -3, "B2" : -2, "B1" : -1,
          "F1" : 0, "F2" : 1, "F3" : 2, "F4" : 3, "F5" : 4, "F6" : 5, "F7" : 6}
num_floors = {-4 : "B4", -3 : "B3", -2 : "B2", -1 : "B1",
          0 : "F1", 1 : "F2", 2 : "F3", 3 : "F4", 4 : "F5", 5 : "F6", 6 : "F7"}

pattern = re.compile(
    r'\[\s*(?P<time>\d+\.\d+)\]\s*'             # 时间戳，格式为小数，位于中括号内
    r'(?P<action>ARRIVE|OPEN|CLOSE|IN|OUT|RECEIVE|SCHE|UPDATE)-'          # 动作，后跟连字符
    r'(?P<param1>[^-]+)-'                            # 第一个参数
    r'(?P<param2>[^-]+)'                             # 第二个参数
    r'(?:-(?P<param3>[^-\n]+))?'                      # 第三个参数（可选，用于 IN 情况）
    r'(?:-(?P<param4>[^-\n]+))?'                      # 第四个参数（可选，用于 OUT 情况）
)

class elevator:
    passengers = {}
    arrivedPassengers = []
    ###  hw6  ###
    received_passengers = []
    onboard_passengers = []

    updateTimeLimit = 1.0 - math.exp(-10)
    def __init__(self, elevator_id):
        self.elevator_id = elevator_id
        self.floor = "F1"
        self.arriveTime = 0
        self.openTime = 0
        self.error = []
        self.door = "close"
        self.sum = 0
        self.onBoard = []
        ###  hw6  ###
        self.received = []
        self.isSche = False
        self.arriveTimeLimit = 0.4 - math.exp(-10)
        self.opencloseTimeLimit = 0.4 - math.exp(-10)
        self.sche_floor = "!!"
        self.up_floor = "F7"
        self.down_floor = "B4"
        self.shared_floor = "!!"
        self.other_elevator = None
        self.updateTime = 0
        self.isUpdate = False

    @classmethod
    def update_passengers(cls, passengers):
        cls.passengers = passengers

    def arrive(self, floor, arriveTime):
        # 判断楼层是否合法
        if floor in floors and self.floor in floors:
            # 判断运行时间是否合法
            if (self.arriveTime != 0) and (arriveTime - self.arriveTime < self.arriveTimeLimit):
                self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: Elevator move too fast arriveTime: {arriveTime} self.arriveTime: {self.arriveTime}")
            # 一次只能移动一层
            if (abs(floors.get(floor) - floors.get(self.floor)) > 1):
                self.error.append(
                    f"[{arriveTime}] elevator{self.elevator_id}: elevator move multiple floors at a time")
            # 不可以超出移动范围
            if not (floors.get(floor) <= floors.get(self.up_floor) and floors.get(floor) >= floors.get(self.down_floor)):
                self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: elevator move out of bounds")
        else:
            if floor not in floors:
                self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: elevator move to {floor} nonexistent floor")
            elif self.floor not in floors:
                self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: elevator on {self.floor} nonexistent floor")

        # 移动状态下不能开门
        if self.door == "open":
            self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: elevator move with door open")

        # 没有receive和乘客且   不在共享楼层   的情况下不能移动
        if self.isSche == False and len(self.received) == 0 and self.floor != self.shared_floor:
            self.error.append(f"[{arriveTime}]elevator{self.elevator_id}: move without receive")


        # 不可以撞车
        if self.other_elevator:
            if floor == self.other_elevator.floor:
                self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: elevator crash into other elevator")

        # 升级时不能移动
        if self.isUpdate:
            self.error.append(f"[{arriveTime}] elevator{self.elevator_id}: cant move when update")

        self.arriveTime = arriveTime
        self.floor = floor

    def open(self, floor, openTime):
        # 判断楼层是否合法
        if floor not in floors:
            self.error.append(f"[{openTime}] elevator{self.elevator_id}: {floor} nonexistent floor")

        # 只有在关门状态下才能开门
        if (self.door == "open"):
            self.error.append(f"[{openTime}] elevator{self.elevator_id}: Elevator already open")

        # 开门楼层必须和当前楼层相同
        if floor != self.floor:
            self.error.append(f"[{openTime}] elevartor{self.elevator_id}: open door on wrong floor")

        # sche时不可以参与调度
        if self.isSche and self.floor != self.sche_floor:
            self.error.append(f"[{openTime}] elevator{self.elevator_id}: open is not allowed when sche")

        # 升级时不可以参与调度
        if self.isUpdate:
            self.error.append(f"[{openTime}] elevator{self.elevator_id}: cant open when update")

        self.openTime = openTime
        self.door = "open"

    def close(self, floor, closeTime):
        # 判断楼层是否合法
        if floor not in floors:
            self.error.append(f"[{closeTime}] elevator{self.elevator_id}: {floor} nonexistent floor")

        # 只有在开门时才能关门
        if (self.door == "close"):
            self.error.append(f"[{closeTime}] elevator{self.elevator_id}: Elevator already closed")
        # 检查开关门间隔
        elif (closeTime - self.openTime < self.opencloseTimeLimit):
                self.error.append(f"[{closeTime}] elevator{self.elevator_id}: door close too fast openTime: {self.openTime} closeTime: {closeTime}")

        # 关门楼层必须和当前楼层相同
        if floor != self.floor:
            self.error.append(f"[{closeTime}] elevartor{self.elevator_id}: close door on wrong floor")

        # sche时不可以参与调度
        if self.isSche and self.floor != self.sche_floor:
            self.error.append(f"[{closeTime}] elevator{self.elevator_id}: close is not allowed when sche")

        # 升级时不能开门
        if self.isUpdate:
            self.error.append(f"[{closeTime}] elevator{self.elevator_id}: cant close when update")

        self.door = "close"
        self.arriveTime = closeTime

    def into(self, person_id, floor, inTime):
        # 判断楼层是否合法
        if floor not in floors:
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: {floor} nonexistent floor")

        # 只能进入对应电梯
        if person_id not in self.received:
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: passenger {person_id} get on wrong elevator")

        # 开门状态下才能进
        if (self.door == "close"):
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: cant into elevator with door close ")

        # 在电梯外才能进
        if person_id in self.onBoard:
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: passenger {person_id} already in elevator")

        # 进入楼层必须和当前楼层相同
        if floor != self.floor:
            self.error.append(f"[{inTime}] elevartor{self.elevator_id}: passenger {person_id} get on elevator at different floor")
        if elevator.passengers.get(person_id).get("from") != floor:
            self.error.append(f"[{inTime}] elevartor{self.elevator_id}: passenger {person_id} is on floor "
                              f"{elevator.passengers.get(person_id).get('from')}, but get on elevator on floor {floor}")

        # 乘客只能进入分配的电梯
        if person_id not in self.received:
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: passenger{person_id} should get on received elevator")

        # sche期间不得参与调度
        if self.isSche:
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: passenger{person_id} should not into elevator when sche")

        # 升级时不能上客
        if self.isUpdate:
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: passenger{person_id} cant get on elevator when update")

        self.sum += 1
        self.onBoard.append(person_id)

        if (self.sum > 6):
            self.error.append(f"[{inTime}] elevator{self.elevator_id}: Elevator is full")

    def out(self, outType, person_id, floor, outTime):
        # 判断楼层是否合法
        if floor not in floors:
            self.error.append(f"[{outTime}] elevator{self.elevator_id}: {floor} nonexistent floor")

        # 开门状态下才能出
        if (self.door == "close"):
            self.error.append(f"[{outTime} elevator{self.elevator_id}: cant out elevator with door close")

        # 在电梯内才能出
        if (person_id not in self.onBoard):
            self.error.append(f"[{outTime}] elevator{self.elevator_id}: passenger {person_id} already out elevator")

        # 出去楼层必须和当前楼层相同
        if floor != self.floor:
            self.error.append(f"[{outTime}] elevartor{self.elevator_id}: passenger {person_id} get off elevator at different floor")

        # 乘客目的地必须符合F/S
        if outType == "S":
            if elevator.passengers.get(person_id).get("to") != floor:
                self.error.append(f"[{outTime}] elevartor{self.elevator_id}: passenger {person_id} has target floor "
                                  f"{elevator.passengers.get(person_id).get("to")}, but OUT-S on {floor}")
        else:
            if elevator.passengers.get(person_id).get("to") == floor:
                self.error.append(f"[{outTime}] elevator{self.elevator_id}: passenger {person_id} has arrived target floor "
                                  f"but OUT-F on {floor}")

        # sche期间不得调度
        if self.isSche and floor != self.sche_floor:
            self.error.append(f"[{outTime}] elevator{self.elevator_id}: passenger{person_id} should not out "
                              f"before arriving on target floor when sche")

        # 升级时不能上客
        if self.isUpdate:
            self.error.append(f"[{outTime}] elevator{self.elevator_id}: passenger{person_id} cant get off elevator when update")

        self.sum -= 1
        elevator.passengers.get(person_id).update({"from" : floor})

        if person_id in self.onBoard:
            self.onBoard.remove(person_id)
        if person_id in self.received:
            self.received.remove(person_id)
        if person_id in elevator.received_passengers:
            elevator.received_passengers.remove(person_id)
        if person_id in elevator.passengers:
            elevator.onboard_passengers.remove(person_id)
        if (elevator.passengers.get(person_id).get("to") == self.floor):
            elevator.arrivedPassengers.append(person_id)

    def beginSche(self, speed, target_floor, beginTime):
        self.arriveTimeLimit = speed - math.exp(-10)
        self.opencloseTimeLimit = 1 - math.exp(-10)
        self.sche_floor = target_floor
        self.isSche = True
        self.arriveTime = beginTime

        # begin sche时电梯应该静止
        if self.door != "close":
            self.error.append(f"[{beginTime}] elevator{self.elevator_id}: door must be close when begin sche")
        for person_id in self.received:
            if person_id in elevator.received_passengers:
                elevator.received_passengers.remove(person_id)
        self.received.clear()

    def endSche(self, endTime):
        self.arriveTimeLimit = 0.4 - math.exp(-10)
        self.opencloseTimeLimit = 0.4 - math.exp(-10)
        self.sche_floor = "!!"
        self.isSche = False

        # 解释调度时电梯内不得有人，电梯门必须关闭
        if self.door != "close":
            self.error.append(f"[{endTime}] elevator{self.elevator_id}: door must be close when sche end")
        if len(self.onBoard) != 0:
            self.error.append(f"[{endTime}] elevator{self.elevator_id}: elevator must be empty when sche end")

    def receive(self, person_id, receive_time):
        if len(self.received) == 0 and self.floor != self.shared_floor:
            self.arriveTime = receive_time
        self.received.append(person_id)

        # sche时电梯不得参与调度
        if self.isSche:
            self.error.append(f"[{receive_time}] elevator{self.elevator_id}: cant receive when sche")

        # 升级时不能上客
        if self.isUpdate:
            self.error.append(f"[{receive_time}] elevator{self.elevator_id}: cant receive when update")

    def beginUpdate(self, other_elevator, type, sharedFloor, updateTime):
        # 楼层合法
        if sharedFloor not in floors:
            self.error.append(f"[{updateTime}] elevator{self.elevator_id}: update transfer floor not exist")

        # 电梯内没有人
        if len(self.onBoard) != 0:
            self.error.append(f"[{updateTime}] elevator{self.elevator_id}: elevator must be empty when update begin")

        # 电梯关门
        if self.door != "close":
            self.error.append(f"[{updateTime}] elevator{self.elevator_id}: door must be close when update begin")

        if type == "A":
            self.down_floor = sharedFloor
            self.floor = num_floors.get(floors.get(sharedFloor) + 1)
        elif type == "B":
            self.up_floor = sharedFloor
            self.floor = num_floors.get(floors.get(sharedFloor) - 1)

        self.updateTime = updateTime
        self.other_elevator = other_elevator
        self.arriveTimeLimit = 0.2 - math.exp(-10)
        self.isUpdate = True
        self.shared_floor = sharedFloor

        for person_id in self.received:
            if person_id in elevator.received_passengers:
                elevator.received_passengers.remove(person_id)
        self.received.clear()

    def endUpdate(self, endTime):
        if endTime - self.updateTime < elevator.updateTimeLimit:
            self.error.append(f"[{endTime}] elevator{self.elevator_id}: update too fast")

        self.isUpdate = False
        self.arriveTime = endTime

def compare(passengers, output, thread_id):
    elevator.update_passengers(passengers)
    elevators = []
    errors = []
    nowTime = 0
    sche = {}
    end = {}

    update = {}

    # 创建电梯对象
    for i in range(1, 7):
        elevators.append(elevator(i))

    # 解析输入
    for line in output:
        m = pattern.match(line)
        if m:
            outdict = m.groupdict()
            # 将时间戳转换为 float 类型
            outdict['time'] = float(outdict['time'])

            if outdict['time'] < nowTime:
                errors.append(f"[{outdict['time']}] 输出时间戳应该为非减")
            nowTime = outdict['time']

            if outdict['action'] == 'ARRIVE':
                elevators[int(outdict['param2']) - 1].arrive(outdict['param1'], outdict['time'])
            elif outdict['action'] == 'OPEN':
                elevators[int(outdict['param2']) - 1].open(outdict['param1'], outdict['time'])
            elif outdict['action'] == 'CLOSE':
                elevators[int(outdict['param2']) - 1].close(outdict['param1'], outdict['time'])
            elif outdict['action'] == 'IN':
                elevators[int(outdict['param3']) - 1].into(int(outdict['param1']), outdict['param2'], outdict['time'])
                elevator.onboard_passengers.append(int(outdict['param1']))
            elif outdict['action'] == 'OUT':
                if not isinstance(outdict['param4'], str):
                    print(outdict['param4'], end="")
                    print(f" is not str: thread = {thread_id}")

                elevators[int(outdict['param4']) - 1].out(outdict['param1'], int(outdict['param2']), outdict['param3'], outdict['time'])
                if int(outdict['param2']) in elevator.onboard_passengers:
                    elevator.onboard_passengers.remove(int(outdict['param2']))
                if int(outdict['param2']) in elevator.received_passengers:
                    elevator.received_passengers.remove(int(outdict['param2']))
            elif outdict['action'] == 'RECEIVE':
                if int(outdict['param1']) in elevator.received_passengers:
                    errors.append(f"[{outdict['time']}]passenger{int(outdict['param1'])} has been received")
                if int(outdict['param1']) in elevator.onboard_passengers:
                    errors.append(f"[{outdict['time']}]passenger{int(outdict['param1'])} is on elevator")
                elevators[int(outdict['param2']) - 1].receive(int(outdict['param1']), outdict['time'])
                elevator.received_passengers.append(int(outdict['param1']))
            elif outdict['action'] == 'SCHE':
                if outdict['param1'] == 'ACCEPT':
                    if outdict['param2'] in sche:
                        errors.append(f"[{outdict['time']}]SCHE of elevator{outdict['param2']} timeout")
                    else:
                        sche.update({outdict['param2']: {'time' : outdict['time'],
                             'speed' : float(outdict['param3']), 'target_floor' : outdict['param4']}})
                elif outdict['param1'] == 'BEGIN':
                    if outdict['param2'] not in sche:
                        errors.append(f"[{outdict['time']}]SCHE of elevator{outdict['param2']} doesnt exist")
                    elevators[int(outdict['param2']) - 1].beginSche(sche[outdict['param2']]['speed'],
                        sche[outdict['param2']]['target_floor'], outdict['time'])
                elif outdict['param1'] == 'END':
                    if outdict['param2'] in sche:
                        if outdict['time'] - sche[outdict['param2']]['time'] >= 6:
                            errors.append(f"[{outdict['time']}]SCHE of elevator{outdict['param2']} timeout")
                        sche.pop(outdict['param2'])
                    else:
                        errors.append(f"[{outdict['time']}]SCHE of elevator{outdict['param2']} doesnt exist")
                    elevators[int(outdict['param2']) - 1].endSche(outdict['time'])
            elif outdict['action'] == 'UPDATE':
                'UPDATE - ACCEPT - A电梯ID - B电梯ID - 目标楼层'
                '[时间戳]UPDATE-BEGIN-A电梯ID-B电梯ID'
                '[时间戳]UPDATE-END-A电梯ID-B电梯ID'
                if outdict['param1'] == 'ACCEPT':
                    if outdict['param2'] in update:
                        errors.append(f"[{outdict['time']}] update of elevator{outdict['param2']} timeout]")
                    elif outdict['param3'] in update:
                        errors.append(f"[{outdict['time']}] update of elevator{outdict['param3']} timeout]")
                    update.update({outdict['param2']: {'shared_floor' : outdict['param4'], 'time' : outdict['time']}})
                    update.update({outdict['param3']: {'shared_floor' : outdict['param4'], 'time' : outdict['time']}})
                elif outdict['param1'] == 'BEGIN':
                    if outdict['param2'] not in update or outdict['param3'] not in update:
                        errors.append(f"[{outdict['time']}] update of elevator{outdict['param2']} and elevator{outdict['param3']} not exits]")
                    elevators[int(outdict['param2']) - 1].beginUpdate(elevators[int(outdict['param3']) - 1], "A", update[outdict['param2']]['shared_floor'], outdict['time'])
                    elevators[int(outdict['param3']) - 1].beginUpdate(elevators[int(outdict['param2']) - 1], "B", update[outdict['param3']]['shared_floor'], outdict['time'])
                elif outdict['param1'] == 'END':
                    if outdict['param2'] in update and outdict['param3'] in update:
                        if outdict['time'] - update[outdict['param2']]['time'] > 6.0:
                            errors.append(f"[{outdict['time']}] update of elevator{outdict['param2']} and elevator{outdict['param3']} timeout")
                        update.pop(outdict['param2'])
                        update.pop(outdict['param3'])
                    else:
                        errors.append(f"[{outdict['time']}] update of elevator{outdict['param2']} and elevator{outdict['param3']} not exits]")
                    elevators[int(outdict['param2']) - 1].endUpdate(outdict['time'])
                    elevators[int(outdict['param3']) - 1].endUpdate(outdict['time'])
        else:
            print("No match:", line)

    for elevator_id in sche.keys():
        errors.append(f"SCHE of elevator{elevator_id} doesnt handle")

    for elevator_id in update.keys():
        errors.append(f"UPDATE of elevator{elevator_id} doesnt handle")

    for i in range(6):
        if elevators[i].door == "open":
            elevators[i].error.append(f"elevator{i}: end with door open")

    for i in range(6):
        errors.extend(elevators[i].error)

    WA = False
    subdir = "Info"
    subsubdir = f"thread{thread_id}"
    dir = os.path.join(subdir, subsubdir)
    os.makedirs(dir, exist_ok=True)
    with open(os.path.join(dir, "errorInfo"), "w") as f:
        if len(errors) > 0:
            WA = True
            for error in errors:
                print(error, file=f)

    with open(os.path.join(dir, "passengerInfo"), "w") as f:
        for person_id in passengers:
            if person_id not in elevator.arrivedPassengers:
                WA = True
                print(f"passenger-{person_id} not arrive", file=f)

    if WA == True:
        return True
    else:
        return False



