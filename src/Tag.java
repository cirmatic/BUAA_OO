import com.oocourse.spec3.main.EmojiMessageInterface;
import com.oocourse.spec3.main.ForwardMessageInterface;
import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.RedEnvelopeMessageInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.HashMap;

public class Tag implements TagInterface {

    private final int id;
    private final HashMap<Integer, PersonInterface> persons = new HashMap<>();
    private long ageSum = 0;
    private long ageSquareSum = 0;
    private int valueSum = 0;

    public Tag(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public boolean equals(Object obj) {
        if (obj instanceof TagInterface) {
            return ((TagInterface) obj).getId() == this.id;
        }
        return false;
    }

    public void addPerson(PersonInterface person) {
        if (!hasPerson(person)) {
            this.persons.put(person.getId(), person);
            this.ageSum += person.getAge();
            this.ageSquareSum += ((long) person.getAge()) * ((long) person.getAge());

            // 维护valueSum
            for (PersonInterface p : persons.values()) {
                if (p.isLinked(person)) {
                    valueSum += p.queryValue(person) * 2; // 双向关系
                }
            }
        }
    }

    public boolean hasPerson(PersonInterface person) {
        return this.persons.containsKey(person.getId());
    }

    public int getAgeMean() {
        int size = this.persons.size();
        if (size == 0) {
            return 0;
        }
        return (int) (this.ageSum / size);
    }

    public int getAgeVar() {
        int size = this.persons.size();
        if (size == 0) {
            return 0;
        }
        int mean = getAgeMean();
        return (int) ((this.ageSquareSum - 2 * mean * this.ageSum + (long) size * mean * mean)
                / size);
    }

    public void delPerson(PersonInterface person) {
        if (hasPerson(person)) {
            // 维护valueSum
            for (PersonInterface p : persons.values()) {
                if (p.isLinked(person)) {
                    valueSum -= p.queryValue(person) * 2;
                }
            }

            this.ageSum -= person.getAge();
            this.ageSquareSum -= ((long) person.getAge()) * ((long) person.getAge());
            this.persons.remove(person.getId());
        }
    }

    public int getSize() {
        return this.persons.size();
    }

    public int getValueSum() {
        return valueSum;
    }

    // help method
    public void modifyValueSum(int modifyValue) {
        this.valueSum += modifyValue;
    }

    public void receiveMessage(MessageInterface message) {
        for (PersonInterface p : persons.values()) {
            p.addSocialValue(message.getSocialValue());
            ((Person) p).addMessage(message);
        }
    }

    public void receiveEmojiMessage(EmojiMessageInterface message) {
        for (PersonInterface p : persons.values()) {
            p.addSocialValue(message.getSocialValue());
            ((Person) p).addMessage(message);
        }
    }

    public void receiveRedEnvelopeMessage(RedEnvelopeMessageInterface message, int perMoney) {
        for (PersonInterface p : persons.values()) {
            p.addSocialValue(message.getSocialValue());
            p.addMoney(perMoney);
            ((Person) p).addMessage(message);
        }
    }

    public void receiveForwardMessage (ForwardMessageInterface message) {
        for (PersonInterface pi : persons.values()) {
            pi.addSocialValue(message.getSocialValue());
            Person p  = (Person) pi;
            p.addReceivedArticle(message.getArticleId());
            p.addMessage(message);
        }
    }
}
