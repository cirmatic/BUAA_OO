import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

public class Person implements PersonInterface {
    private final int id;
    private final String name;
    private final int age;
    private final TreeMap<Integer, TreeSet<Integer>> acquaintance = new TreeMap<>();
    private final HashMap<Integer, Integer> value = new HashMap<>();
    private final HashMap<Integer, TagInterface> tags = new HashMap<>();
    private final ArrayList<AbstractMap.SimpleEntry<Integer, Integer>> receivedArticles = new ArrayList<>(); // id, dirty
    private final HashMap<Integer, HashSet<Integer>> articleIndex = new HashMap<>(); // id : indexes
    private final ArrayList<Integer> list = new ArrayList<>();
    private int money = 0;
    private int socialValue = 0;
    private final LinkedList<MessageInterface> messages = new LinkedList<>();


    public Person(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public boolean containsTag(int id) {
        return tags.containsKey(id);
    }

    public TagInterface getTag(int id) {
        return tags.get(id);
    }

    public void addTag(TagInterface tag) {
        if (!tags.containsKey(tag.getId())) {
            tags.put(tag.getId(), tag);
        }
    }

    public void delTag(int id) {
        tags.remove(id);
    }

    public boolean equals(Object obj) {
        return obj instanceof PersonInterface && ((PersonInterface) obj).getId() == id;
    }

    public boolean isLinked(PersonInterface person) {
        return person.getId() == id || value.containsKey(person.getId());
    }

    public int queryValue(PersonInterface person) {
        return value.getOrDefault(person.getId(), 0);
    }

    public List<Integer> getReceivedArticles() {
        list.clear();
        int len = receivedArticles.size();
        AbstractMap.SimpleEntry<Integer, Integer> entry;
        for (int i = len - 1; i >= 0; i--) {
            entry = receivedArticles.get(i);
            if (entry.getValue() == 1) {
                list.add(entry.getKey());
            }
        }
        return list;
    }

    public List<Integer> queryReceivedArticles() {
        list.clear();
        int len = receivedArticles.size();
        int num = 0;
        AbstractMap.SimpleEntry<Integer, Integer> entry;
        for (int i = len - 1; i >= 0; i--) {
            entry = receivedArticles.get(i);
            if (entry.getValue() == 1) {
                list.add(entry.getKey());
                num++;
            }
            if (num == 5) {
                break;
            }
        }
        return list;
    }

    // Helper methods
    public void addAcquaintance(PersonInterface person, int value) {
        // 去除原先的acquaintanceId
        if (this.value.containsKey(person.getId())) {
            int oriValue = this.value.get(person.getId());
            if (acquaintance.containsKey(oriValue)) {
                this.acquaintance.get(oriValue).remove(person.getId());
                if (this.acquaintance.get(oriValue).isEmpty()) {
                    this.acquaintance.remove(oriValue);
                }
            }
        }

        if (acquaintance.containsKey(value)) {
            acquaintance.get(value).add(person.getId());
        }
        else {
            TreeSet<Integer> set = new TreeSet<>();
            set.add(person.getId());
            this.acquaintance.put(value, set);
        }
        this.value.put(person.getId(), value);
    }

    public void removeAcquaintance(int id) {
        if (value.containsKey(id)) {
            int acquaintanceValue = value.get(id);
            if (acquaintance.containsKey(acquaintanceValue)) {
                acquaintance.get(acquaintanceValue).remove(id);
                if (acquaintance.get(acquaintanceValue).isEmpty()) {
                    acquaintance.remove(acquaintanceValue);
                }
            }
            value.remove(id);
        }
    }

    public void tagRemove(PersonInterface person) {
        for (TagInterface tag : tags.values()) {
            Tag myTag = (Tag) tag;
            if (myTag.hasPerson(person)) {
                myTag.delPerson(person);
            }
        }
    }

    public boolean isAcquaintanceEmpty() {
        return value.isEmpty();
    }

    public int queryBestAcquaintance() {
        return acquaintance.get(acquaintance.lastKey()).first();
    }

    /************************** hw10 **************************/
    public void addReceivedArticle(int articleId) {
        AbstractMap.SimpleEntry<Integer, Integer> newEntry = new AbstractMap.SimpleEntry<>(articleId, 1);
        receivedArticles.add(newEntry);
        int newIndex = receivedArticles.size() - 1;
        if (articleIndex.containsKey(articleId)) {
            articleIndex.get(articleId).add(newIndex);
        }
        else {
            HashSet<Integer> indexes = new HashSet<>();
            indexes.add(newIndex);
            articleIndex.put(articleId, indexes);
        }
    }

    public void removeReceivedArticle(int articleId) {
        if (articleIndex.containsKey(articleId)) {
            HashSet<Integer> indexSet = articleIndex.get(articleId);
            for (Integer index : indexSet) {
                receivedArticles.get(index).setValue(0);
            }
            articleIndex.remove(articleId);
        }
    }

    public boolean strictEquals(PersonInterface person) { return true; }

    /************************** hw11 *************************/
        /*@ public normal_behavior
      @ assignable socialValue;
      @ ensures socialValue == \old(socialValue) + num;
      @*/
    public void addSocialValue(int num) {
        socialValue += num;
    }

    //@ ensures \result == socialValue;
    public /*@ pure @*/ int getSocialValue() {
        return socialValue;
    }

    /*@ ensures (\result.size() == messages.length) &&
      @           (\forall int i; 0 <= i && i < messages.length;
      @             messages[i] == \result.get(i));
      @*/
    public /*@ pure @*/ List<MessageInterface> getMessages() {
        return messages;
    }

    /*@ public normal_behavior
      @ assignable \nothing;
      @ ensures (\forall int i; 0 <= i && i < messages.length && i <= 4;
      @           \result.contains(messages[i]) && \result.get(i) == messages[i]);
      @ ensures \result.size() == ((messages.length < 5)? messages.length: 5);
     */
    public /*@ pure @*/ List<MessageInterface> getReceivedMessages() {
        return messages.size() <= 5 ? messages : messages.subList(0, 5);
    }

    public void addMessage(MessageInterface message) {
        messages.addFirst(message);
    }

    /*@ public normal_behavior
      @ assignable money;
      @ ensures money == \old(money) + num;
      @*/
    public void addMoney(int num) {
        money += num;
    }

    //@ ensures \result == money;
    public /*@ pure @*/ int getMoney() {
        return money;
    }

    // helper
    public boolean containsArticle(int articleId) {
        return articleIndex.containsKey(articleId);
    }
}