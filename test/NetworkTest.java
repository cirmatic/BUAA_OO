import com.oocourse.spec3.exceptions.ArticleIdNotFoundException;
import com.oocourse.spec3.exceptions.EmojiIdNotFoundException;
import com.oocourse.spec3.exceptions.EqualEmojiIdException;
import com.oocourse.spec3.exceptions.EqualMessageIdException;
import com.oocourse.spec3.exceptions.EqualPersonIdException;
import com.oocourse.spec3.exceptions.EqualRelationException;
import com.oocourse.spec3.exceptions.MessageIdNotFoundException;
import com.oocourse.spec3.exceptions.PersonIdNotFoundException;
import com.oocourse.spec3.exceptions.RelationNotFoundException;
import com.oocourse.spec3.exceptions.TagIdNotFoundException;
import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.PersonInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.*;
public class NetworkTest {
    ArrayList<PersonInterface> person1 = new ArrayList<>();
    ArrayList<PersonInterface> person2 = new ArrayList<>();
    ArrayList<Integer> emojiId = new ArrayList<>();
    ArrayList<Integer> messageId = new ArrayList<>();
    int personNum = 20;
    int emojiNum = 20;

    private final HashMap<Integer, MessageInterface> messages = new HashMap<>();
    private final HashMap<Integer, Integer> emojiMessages = new HashMap<>(); // emojiId : messageId
    private final HashMap<Integer, Integer> emojiHeat = new HashMap<>(); // emojiId : emojiHeat

    // 初始化network
    Network network = new Network();

    @org.junit.Test
    public void deleteColdEmoji() throws EqualPersonIdException, EqualEmojiIdException, EmojiIdNotFoundException, EqualMessageIdException, ArticleIdNotFoundException, RelationNotFoundException, TagIdNotFoundException, MessageIdNotFoundException, PersonIdNotFoundException, EqualRelationException {
        for (int i = 1; i <= personNum; i++) {
            Person newPerson1 = new Person(i, "name", i+1);
            Person newPerson2 = new Person(-i, "name", i+1);
            person1.add(newPerson1);
            person2.add(newPerson2);

            network.addPerson(newPerson1);
            network.addPerson(newPerson2);
            network.addRelation(newPerson1.getId(), newPerson2.getId(), 10);
        }

        for (int i = 1; i <= emojiNum; i++) {
            emojiId.add(i);
            emojiHeat.put(i, 0);
        }

        // 加入所有emoji和emojiMessage和redMessage
        for (int i = 0; i < emojiId.size(); i++) {
            network.storeEmojiId(emojiId.get(i));
            messageId.add(-emojiId.get(i));
        }

        addMessage(0);
        for (int i = 100; i < 110; i++) {
            messageId.add(i);
            Person p1 = new Person(i, "name", i+1);
            Person p2 = new Person(-i, "name", i+1);
            RedEnvelopeMessage redEnvelopeMessage = new RedEnvelopeMessage(messageId.get(messageId.size() - 1), i + 20, p1, p2);
            messages.put(redEnvelopeMessage.getId(), redEnvelopeMessage);

            network.addPerson(p1);
            network.addPerson(p2);
            network.addRelation(p1.getId(), p2.getId(), 10);
            network.addMessage(redEnvelopeMessage);
        }

        for (int j = 0; j < emojiNum; j++) {
            for (int i = 0; i < emojiNum - j; i++) {
                network.sendMessage(messageId.get(i));
                EmojiMessage emojiMessage = (EmojiMessage) messages.get(messageId.get(i));
                emojiMessages.remove(emojiMessage.getEmojiId());
                messages.remove(messageId.get(i));

                emojiHeat.put(emojiId.get(i), emojiHeat.get(emojiId.get(i)) + 1);
            }
            addMessage(j);

        }


        for (int limit = -1; limit <= 20; limit++) {
            check(network.deleteColdEmoji(limit), myDeleteColdEmoji(limit));
        }
    }

    private void addMessage(int j) throws EmojiIdNotFoundException, EqualPersonIdException, EqualMessageIdException, ArticleIdNotFoundException {
        for (int i = 0; i < emojiId.size() - j; i++) {
            EmojiMessage emojiMessage = new EmojiMessage(messageId.get(i), emojiId.get(i), person1.get(i), person2.get(i));
            emojiMessages.put(emojiId.get(i), messageId.get(i));
            messages.put(messageId.get(i), emojiMessage);

            network.addMessage(emojiMessage);
        }
    }

    private void check(int size1, int size2) {
        assertEquals(size1, size2);

        MessageInterface[] newMessages = network.getMessages();
        int[] newEmojiIds = network.getEmojiIdList();
        int[] newEmojiHeats = network.getEmojiHeatList();

        // 检查Id和Heat等长
        assertEquals(newEmojiIds.length, newEmojiHeats.length);

        // 检查Id和Heat内容
        for (Integer id : emojiHeat.keySet()) {
            boolean flag = false;
            for (int i = 0; i < newEmojiIds.length; i++) {
                if (id == newEmojiIds[i] && emojiHeat.get(id) == newEmojiHeats[i]) {
                    flag = true;
                    break;
                }
            }
            assertTrue(flag);
        }
        for (int i = 0; i < newEmojiIds.length; i++) {
            if (!(emojiHeat.containsKey(newEmojiIds[i]) && emojiHeat.get(newEmojiIds[i]) == newEmojiHeats[i])) {
                fail();
            }
        }

        // 检查message
        for (MessageInterface m : newMessages) {
            assertTrue(messages.containsKey(m.getId()));

            assertEquals(messages.get(m.getId()), m);
        }
        for (MessageInterface m : messages.values()) {
            boolean flag = false;
            for (MessageInterface nm : newMessages) {
                if (nm.equals(m)) {
                    flag = true;
                    break;
                }
            }
            assertTrue(flag);
        }
    }

    private boolean myPureCheck(HashSet<PersonInterface> oldPersons, HashSet<PersonInterface> newPersons) {
        if (oldPersons.size() != newPersons.size()) {
            return false;
        }

        boolean find = false;
        for (PersonInterface oldPerson : oldPersons) {
            find = false;
            for (PersonInterface newPerson : newPersons) {
                if (((Person)oldPerson).strictEquals(newPerson)) {
                    find = true;
                    break;
                }
            }
            if (!find) {
                return false;
            }
        }
        return true;
    }

    private int myDeleteColdEmoji(int limit) {
        for (Integer id : emojiHeat.keySet()) {
            if (emojiHeat.get(id) < limit) {
                emojiHeat.remove(id);
                messages.remove(emojiMessages.get(id));
                emojiMessages.remove(id);
            }
        }
        return emojiHeat.size();
    }
}