import com.oocourse.spec3.exceptions.ArticleIdNotFoundException;
import com.oocourse.spec3.exceptions.ContributePermissionDeniedException;
import com.oocourse.spec3.exceptions.DeleteArticlePermissionDeniedException;
import com.oocourse.spec3.exceptions.DeleteOfficialAccountPermissionDeniedException;
import com.oocourse.spec3.exceptions.EmojiIdNotFoundException;
import com.oocourse.spec3.exceptions.EqualArticleIdException;
import com.oocourse.spec3.exceptions.EqualEmojiIdException;
import com.oocourse.spec3.exceptions.EqualMessageIdException;
import com.oocourse.spec3.exceptions.EqualOfficialAccountIdException;
import com.oocourse.spec3.exceptions.EqualPersonIdException;
import com.oocourse.spec3.exceptions.EqualRelationException;
import com.oocourse.spec3.exceptions.MessageIdNotFoundException;
import com.oocourse.spec3.exceptions.OfficialAccountIdNotFoundException;
import com.oocourse.spec3.exceptions.PathNotFoundException;
import com.oocourse.spec3.exceptions.TagIdNotFoundException;
import com.oocourse.spec3.exceptions.PersonIdNotFoundException;
import com.oocourse.spec3.exceptions.RelationNotFoundException;
import com.oocourse.spec3.exceptions.EqualTagIdException;
import com.oocourse.spec3.exceptions.AcquaintanceNotFoundException;

import com.oocourse.spec3.main.EmojiMessageInterface;
import com.oocourse.spec3.main.ForwardMessageInterface;
import com.oocourse.spec3.main.MessageInterface;
import com.oocourse.spec3.main.NetworkInterface;
import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.RedEnvelopeMessageInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Network implements NetworkInterface {
    private final HashMap<Integer, PersonInterface> persons = new HashMap<>();
    private final HashMap<Integer, OfficialAccount> accounts = new HashMap<>();
    private final HashSet<Integer> articles = new HashSet<>();
    private final HashMap<Integer, Integer> articleContributors = new HashMap<>();
    private final HashMap<Integer, HashSet<Integer>> adjacency = new HashMap<>();
    private int tripleSum = 0;
    private final UnionFindSet unionFindSet = new UnionFindSet();
    private final HashMap<AbstractMap.SimpleEntry<Integer, Integer>, TagInterface> tags
        = new HashMap<>();
    private final HashMap<Integer, MessageInterface> messages = new HashMap<>();
    private final HashMap<Integer, HashSet<Integer>> emojiMessages =
        new HashMap<>(); // emojiId : messageIds
    private final HashMap<Integer, Integer> emojiHeat = new HashMap<>(); // emojiId : emojiHeat

    public Network() {}

    public boolean containsPerson(int id) {
        return persons.containsKey(id);
    }

    public PersonInterface getPerson(int id) {
        return persons.get(id);
    }

    public void addPerson(PersonInterface person) throws EqualPersonIdException {
        if (containsPerson(person.getId())) {
            throw new EqualPersonIdException(person.getId());
        }
        persons.put(person.getId(), person);
        adjacency.put(person.getId(), new HashSet<>());
        unionFindSet.addElement(person.getId());
    }

    public void addRelation(int id1, int id2, int value)
        throws PersonIdNotFoundException, EqualRelationException {
        PersonInterface p1 = getPerson(id1);
        PersonInterface p2 = getPerson(id2);
        if (p1 == null) {
            throw new PersonIdNotFoundException(id1);
        }
        if (p2 == null) {
            throw new PersonIdNotFoundException(id2);
        }
        if (p1.isLinked(p2)) {
            throw new EqualRelationException(id1, id2);
        }
        ((Person) p1).addAcquaintance(p2, value);
        ((Person) p2).addAcquaintance(p1, value);
        adjacency.get(id1).add(id2);
        adjacency.get(id2).add(id1);
        int common = 0;
        for (int neighbor : adjacency.get(id1)) {
            if (neighbor != id2 && neighbor != id1 && adjacency.get(id2).contains(neighbor)) {
                common++;
            }
        }
        tripleSum += common;
        unionFindSet.union(id1, id2);
        modifyTags(p1, p2, 0);
    }

    public void modifyRelation(int id1, int id2, int value)
        throws PersonIdNotFoundException, EqualPersonIdException, RelationNotFoundException {
        PersonInterface pi1 = getPerson(id1);
        PersonInterface pi2 = getPerson(id2);
        if (pi1 == null) {
            throw new PersonIdNotFoundException(id1);
        }
        if (pi2 == null) {
            throw new PersonIdNotFoundException(id2);
        }
        if (id1 == id2) {
            throw new EqualPersonIdException(id1);
        }
        if (!pi1.isLinked(pi2)) {
            throw new RelationNotFoundException(id1, id2);
        }
        Person p1 = (Person) pi1;
        Person p2 = (Person) pi2;
        int oldValue = p1.queryValue(pi2);
        int newValue = oldValue + value;
        if (newValue > 0) { // 更新关系值
            p1.addAcquaintance(pi2, newValue);
            p2.addAcquaintance(pi1, newValue);
        } else { // 删除关系
            p1.removeAcquaintance(id2);
            p2.removeAcquaintance(id1);
            adjacency.get(id1).remove(id2);
            adjacency.get(id2).remove(id1);
            p1.tagRemove(p2);
            p2.tagRemove(p1);
            int common = countCommonNeighbors(id1, id2);
            tripleSum -= common;
            unionFindSet.delete(id1, id2, adjacency);
        }
        modifyTags(pi1, pi2, oldValue);
    }

    public int queryValue(int id1, int id2)
        throws PersonIdNotFoundException, RelationNotFoundException {
        PersonInterface p1 = getPerson(id1);
        PersonInterface p2 = getPerson(id2);
        if (p1 == null) {
            throw new PersonIdNotFoundException(id1);
        }
        if (p2 == null) {
            throw new PersonIdNotFoundException(id2);
        }
        if (!p1.isLinked(p2)) {
            throw new RelationNotFoundException(id1, id2);
        }
        return p1.queryValue(p2);
    }

    public boolean isCircle(int id1, int id2) throws PersonIdNotFoundException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        }
        if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        }
        return unionFindSet.isSameSet(id1, id2);
    }

    public int queryTripleSum() {
        return tripleSum;
    }

    public void addTag(int personId, TagInterface tag)
        throws PersonIdNotFoundException, EqualTagIdException {
        PersonInterface pi = getPerson(personId);
        if (pi == null) {
            throw new PersonIdNotFoundException(personId);
        }
        Person p = (Person) pi;
        if (p.containsTag(tag.getId())) {
            throw new EqualTagIdException(tag.getId());
        }
        p.addTag(tag);
        tags.put(new AbstractMap.SimpleEntry<>(personId, tag.getId()), tag);
    }

    public void addPersonToTag(int personId1, int personId2, int tagId)
        throws PersonIdNotFoundException, RelationNotFoundException,
        TagIdNotFoundException, EqualPersonIdException {
        PersonInterface pi1 = getPerson(personId1);
        PersonInterface pi2 = getPerson(personId2);
        if (pi1 == null) {
            throw new PersonIdNotFoundException(personId1);
        }
        if (pi2 == null) {
            throw new PersonIdNotFoundException(personId2);
        }
        if (personId1 == personId2) {
            throw new EqualPersonIdException(personId1);
        }
        if (!pi2.isLinked(pi1)) {
            throw new RelationNotFoundException(personId2, personId1);
        }
        Person p2 = (Person) pi2;
        TagInterface tag = p2.getTag(tagId);
        if (tag == null) {
            throw new TagIdNotFoundException(tagId);
        }
        if (tag.hasPerson(pi1)) {
            throw new EqualPersonIdException(personId1);
        }
        if (tag.getSize() <= 999) {
            tag.addPerson(pi1);
        }
    }

    public int queryTagAgeVar(int personId, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        PersonInterface pi = getPerson(personId);
        if (pi == null) {
            throw new PersonIdNotFoundException(personId);
        }
        Person p = (Person) pi;
        TagInterface tag = p.getTag(tagId);
        if (tag == null) {
            throw new TagIdNotFoundException(tagId);
        }
        return tag.getAgeVar();
    }

    public void delPersonFromTag(int personId1, int personId2, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        PersonInterface pi1 = getPerson(personId1);
        PersonInterface pi2 = getPerson(personId2);
        if (pi1 == null) {
            throw new PersonIdNotFoundException(personId1);
        }
        if (pi2 == null) {
            throw new PersonIdNotFoundException(personId2);
        }
        Person p2 = (Person) pi2;
        TagInterface tag = p2.getTag(tagId);
        if (tag == null) {
            throw new TagIdNotFoundException(tagId);
        }
        if (!tag.hasPerson(pi1)) {
            throw new PersonIdNotFoundException(personId1);
        }
        tag.delPerson(pi1);
    }

    public void delTag(int personId, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        PersonInterface p = getPerson(personId);
        if (p == null) {
            throw new PersonIdNotFoundException(personId);
        }
        if (!p.containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        }
        p.delTag(tagId);
        tags.remove(new AbstractMap.SimpleEntry<>(personId, tagId));
    }

    public int queryBestAcquaintance(int id)
        throws PersonIdNotFoundException, AcquaintanceNotFoundException {
        PersonInterface pi = getPerson(id);
        if (pi == null) {
            throw new PersonIdNotFoundException(id);
        }
        Person p = (Person) pi;
        if (p.isAcquaintanceEmpty()) {
            throw new AcquaintanceNotFoundException(id);
        }
        return p.queryBestAcquaintance();
    }

    public int queryTagValueSum(int personId, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        PersonInterface pi = getPerson(personId);
        if (pi == null) {
            throw new PersonIdNotFoundException(personId);
        }
        Person p = (Person) pi;
        TagInterface tag = p.getTag(tagId);
        if (tag == null) {
            throw new TagIdNotFoundException(tagId);
        }
        return tag.getValueSum();
    }

    public int queryCoupleSum() {
        int count = 0;
        HashSet<Integer> visited = new HashSet<>();
        for (PersonInterface p1 : persons.values()) {
            if (visited.contains(p1.getId()) || ((Person) p1).isAcquaintanceEmpty()) {
                continue;
            }
            try {
                int bestId = queryBestAcquaintance(p1.getId());
                PersonInterface p2 = getPerson(bestId);
                if (p2 != null && queryBestAcquaintance(p2.getId()) == p1.getId()) {
                    count++;
                    visited.add(p2.getId());
                }
            } catch (Exception e) { /* 忽略异常情况 */ }
        }
        return count;
    }

    public int queryShortestPath(int id1, int id2)
        throws PersonIdNotFoundException, PathNotFoundException {
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        }
        if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        }
        if (id1 == id2) {
            return 0;
        }
        if (!isCircle(id1, id2)) {
            throw new PathNotFoundException(id1, id2);
        }
        Queue<Integer> queueA = new LinkedList<>();
        HashSet<Integer> visitedA = new HashSet<>();
        queueA.add(id1);
        visitedA.add(id1);
        Queue<Integer> queueB = new LinkedList<>();
        HashSet<Integer> visitedB = new HashSet<>();
        queueB.add(id2);
        visitedB.add(id2);
        int distanceA = 0;
        int distanceB = 0;
        boolean meet = false;
        while (!queueA.isEmpty() && !queueB.isEmpty()) {
            if (distanceA <= distanceB) {
                distanceA++;
                meet = extend(queueA, visitedA, visitedB);
            }
            else {
                distanceB++;
                meet = extend(queueB, visitedB, visitedA);
            }
            if (meet) {
                break;
            }
        }
        if (!meet) {
            throw new PathNotFoundException(id1, id2);
        }
        else {
            return distanceA + distanceB;
        }
    }

    public boolean containsAccount(int id) {
        return accounts.containsKey(id);
    }

    public void createOfficialAccount(int personId, int accountId, String name)
        throws PersonIdNotFoundException, EqualOfficialAccountIdException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        }
        if (accounts.containsKey(accountId)) {
            throw new EqualOfficialAccountIdException(accountId);
        }
        OfficialAccount oa = new OfficialAccount(personId, accountId, name);
        accounts.put(accountId, oa);
        oa.addFollower(getPerson(personId)); // 默认关注自己
    }

    public void deleteOfficialAccount(int personId, int accountId)
        throws PersonIdNotFoundException, OfficialAccountIdNotFoundException,
        DeleteOfficialAccountPermissionDeniedException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        }
        if (!accounts.containsKey(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }
        OfficialAccount oa = accounts.get(accountId);
        if (oa.getOwnerId() != personId) {
            throw new DeleteOfficialAccountPermissionDeniedException(personId, accountId);
        }
        accounts.remove(accountId);
    }

    public boolean containsArticle(int id) {
        return articles.contains(id);
    }

    public void contributeArticle(int personId, int accountId, int articleId)
        throws PersonIdNotFoundException, OfficialAccountIdNotFoundException,
        EqualArticleIdException, ContributePermissionDeniedException {
        PersonInterface pi = getPerson(personId);
        if (pi == null) {
            throw new PersonIdNotFoundException(personId);
        }
        OfficialAccount oa = accounts.get(accountId);
        if (oa == null) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }
        if (articles.contains(articleId)) {
            throw new EqualArticleIdException(articleId);
        }
        if (!oa.containsFollower(pi)) {
            throw new ContributePermissionDeniedException(personId, articleId);
        }
        articles.add(articleId);
        articleContributors.put(articleId, personId);
        oa.addArticle(pi, articleId);
    }

    public void deleteArticle(int personId, int accountId, int articleId)
        throws PersonIdNotFoundException, OfficialAccountIdNotFoundException,
        ArticleIdNotFoundException, DeleteArticlePermissionDeniedException {
        PersonInterface p = getPerson(personId);
        if (p == null) {
            throw new PersonIdNotFoundException(personId);
        }
        OfficialAccount oa = accounts.get(accountId);
        if (oa == null) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }
        if (!oa.containsArticle(articleId)) {
            throw new ArticleIdNotFoundException(articleId);
        }
        if (oa.getOwnerId() != personId) {
            throw new DeleteArticlePermissionDeniedException(personId, articleId);
        }
        oa.removeArticle(articleId);
        oa.removeFollowerArticle(articleId);
        int contributorId = articleContributors.get(articleId);
        oa.minusContribution(contributorId);
    }

    public void followOfficialAccount(int personId, int accountId)
        throws PersonIdNotFoundException, OfficialAccountIdNotFoundException,
        EqualPersonIdException {
        PersonInterface pi = getPerson(personId);
        if (pi == null) {
            throw new PersonIdNotFoundException(personId);
        }
        OfficialAccount oa = accounts.get(accountId);
        if (oa == null) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }
        if (oa.containsFollower(pi)) {
            throw new EqualPersonIdException(personId);
        }
        oa.addFollower(pi);
    }

    public int queryBestContributor(int id) throws OfficialAccountIdNotFoundException {
        OfficialAccount oa = accounts.get(id);
        if (oa == null) {
            throw new OfficialAccountIdNotFoundException(id);
        }
        return oa.getBestContributor();
    }

    public List<Integer> queryReceivedArticles(int id) throws PersonIdNotFoundException {
        PersonInterface p = getPerson(id);
        if (p == null) {
            throw new PersonIdNotFoundException(id);
        }
        return p.queryReceivedArticles();
    }

    /**************************** hw11 *********************/
    public /*@ pure @*/ boolean containsMessage(int id) {
        return messages.containsKey(id);
    }

    public /*@ safe @*/ void addMessage(MessageInterface message) throws
        EqualMessageIdException, EmojiIdNotFoundException,
        EqualPersonIdException, ArticleIdNotFoundException {
        if (containsMessage(message.getId())) {
            throw new EqualMessageIdException(message.getId());
        }
        if (message instanceof EmojiMessageInterface &&
            !containsEmojiId(((EmojiMessageInterface) message).getEmojiId())) {
            throw new EmojiIdNotFoundException(((EmojiMessageInterface) message).getEmojiId());
        }
        if (message instanceof ForwardMessageInterface) {
            if (!containsArticle(((ForwardMessageInterface) message).getArticleId())) {
                throw new
                    ArticleIdNotFoundException(((ForwardMessageInterface) message).getArticleId());
            }
            Person p1 = (Person) message.getPerson1();
            if (!p1.containsArticle(((ForwardMessageInterface) message).getArticleId())) {
                throw new
                    ArticleIdNotFoundException(((ForwardMessageInterface) message).getArticleId());
            }
        }
        if (message.getType() == 0 && message.getPerson1().equals(message.getPerson2())) {
            throw new EqualPersonIdException(message.getPerson1().getId());
        }

        messages.put(message.getId(), message);
        if (message instanceof EmojiMessageInterface) {
            int emojiId = ((EmojiMessageInterface) message).getEmojiId();
            if (emojiMessages.containsKey(emojiId)) {
                emojiMessages.get(emojiId).add(message.getId());
            }
            else {
                HashSet<Integer> messageIds = new HashSet<>();
                messageIds.add(message.getId());
                emojiMessages.put(emojiId, messageIds);
            }
        }
    }

    public MessageInterface getMessage(int id) {
        return messages.get(id);
    }

    public void sendMessage(int id) throws
        RelationNotFoundException, MessageIdNotFoundException, TagIdNotFoundException {
        if (!messages.containsKey(id)) {
            throw new MessageIdNotFoundException(id);
        }
        MessageInterface message = messages.get(id);
        if (message.getType() == 0) {
            sendMessageType0(message);
        } else if (message.getType() == 1) {
            sendMessageType1(message);
        } else {
            return;
        }
        messages.remove(id);
        if (message instanceof EmojiMessageInterface) {
            int emojiId = ((EmojiMessageInterface) message).getEmojiId();
            emojiMessages.get(emojiId).remove(message.getId());
            if (emojiMessages.get(emojiId).isEmpty()) {
                emojiMessages.remove(emojiId);
            }
        }
    }

    private void sendMessageType0(MessageInterface message) throws RelationNotFoundException {
        PersonInterface person1 = message.getPerson1();
        PersonInterface person2 = message.getPerson2();
        if (!person1.isLinked(person2)) {
            throw new RelationNotFoundException(person1.getId(), person2.getId());
        }
        person1.addSocialValue(message.getSocialValue()); // 增加社交值
        person2.addSocialValue(message.getSocialValue());
        if (message instanceof RedEnvelopeMessageInterface) {
            int money = ((RedEnvelopeMessageInterface) message).getMoney();
            person1.addMoney(-money);
            person2.addMoney(money);
        }
        if (message instanceof ForwardMessageInterface) {
            int articleId = ((ForwardMessageInterface) message).getArticleId();
            ((Person) person2).addReceivedArticle(articleId);
        }
        if (message instanceof EmojiMessageInterface) {
            int emojiId = ((EmojiMessageInterface) message).getEmojiId();
            emojiHeat.put(emojiId, emojiHeat.get(emojiId) + 1);
        }
        ((Person) person2).addMessage(message); // 发送消息
    }

    private void sendMessageType1(MessageInterface message) throws TagIdNotFoundException {
        PersonInterface person1 = message.getPerson1();
        Tag tag = (Tag) message.getTag();
        if (!person1.containsTag(tag.getId())) {
            throw new TagIdNotFoundException(tag.getId());
        }
        person1.addSocialValue(message.getSocialValue());
        if (message instanceof RedEnvelopeMessageInterface) { // 处理红包消息的分摊
            if (tag.getSize() > 0) {
                int totalMoney = ((RedEnvelopeMessageInterface) message).getMoney();
                int numMember = tag.getSize();
                int perMoney = totalMoney / numMember;
                person1.addMoney(-(perMoney * numMember));
                tag.receiveRedEnvelopeMessage((RedEnvelopeMessageInterface) message, perMoney);
            }
        }
        else if (message instanceof ForwardMessageInterface) { // 处理转发消息
            if (tag.getSize() > 0) {
                tag.receiveForwardMessage((ForwardMessageInterface) message);
            }
        }
        else if (message instanceof EmojiMessageInterface) { // 处理表情消息的热度
            int emojiId = ((EmojiMessageInterface) message).getEmojiId();
            emojiHeat.put(emojiId, emojiHeat.get(emojiId) + 1);
            tag.receiveEmojiMessage((EmojiMessageInterface) message);
        }
        else { // 处理普通消息
            tag.receiveMessage(message);
        }
    }

    public int querySocialValue(int id) throws PersonIdNotFoundException {
        PersonInterface pi = getPerson(id);
        if (pi == null) {
            throw new PersonIdNotFoundException(id);
        }
        return pi.getSocialValue();
    }

    public List<MessageInterface> queryReceivedMessages(int id) throws PersonIdNotFoundException {
        PersonInterface pi = getPerson(id);
        if (pi == null) {
            throw new PersonIdNotFoundException(id);
        }
        return pi.getReceivedMessages();
    }

    public boolean containsEmojiId(int id) {
        return emojiHeat.containsKey(id);
    }

    public void storeEmojiId(int id) throws EqualEmojiIdException {
        if (containsEmojiId(id)) {
            throw new EqualEmojiIdException(id);
        }
        emojiHeat.put(id, 0);
    }

    public int queryMoney(int id) throws PersonIdNotFoundException {
        PersonInterface pi = getPerson(id);
        if (pi == null) {
            throw new PersonIdNotFoundException(id);
        }
        return pi.getMoney();
    }

    public int queryPopularity(int id) throws EmojiIdNotFoundException {
        if (!containsEmojiId(id)) {
            throw new EmojiIdNotFoundException(id);
        }
        return emojiHeat.get(id);
    }

    public int deleteColdEmoji(int limit) {
        Iterator<Map.Entry<Integer, Integer>> iterator = emojiHeat.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            if (entry.getValue() < limit) {
                iterator.remove();
                if (emojiMessages.containsKey(entry.getKey())) {
                    for (Integer messageId : emojiMessages.get(entry.getKey())) {
                        messages.remove(messageId);
                    }
                    emojiMessages.remove(entry.getKey());
                }
            }
        }
        return emojiHeat.size();
    }

    // Helper methods
    private int countCommonNeighbors(int id1, int id2) {
        HashSet<Integer> neighbors1 = adjacency.get(id1);
        HashSet<Integer> neighbors2 = adjacency.get(id2);
        int count = 0;
        for (int n : neighbors1) {
            if (neighbors2.contains(n) && n != id1 && n != id2) { count++; }
        }
        return count;
    }

    private boolean extend(Queue<Integer> queueThis,
        HashSet<Integer> visitedThis, HashSet<Integer> visitedOther) {
        int size = queueThis.size();
        int cur;
        while (size-- > 0) {
            cur = queueThis.poll();
            for (int id : adjacency.get(cur)) {
                if (visitedThis.contains(id)) { continue; }
                visitedThis.add(id);
                if (visitedOther.contains(id)) { return true; }
                queueThis.offer(id);
            }
        }
        return false;
    }

    private void modifyTags(PersonInterface person1, PersonInterface person2, int oldValue) {
        int newValue = person1.queryValue(person2);
        for (TagInterface tag : tags.values()) {
            if (tag.hasPerson(person1) && tag.hasPerson(person2)) {
                ((Tag) tag).modifyValueSum(2 * newValue - 2 * oldValue);
            }
        }
    }

    public MessageInterface[] getMessages() {
        return null;
    }

    public int[] getEmojiIdList() {
        return null;
    }

    public int[] getEmojiHeatList() {
        return null;
    }
}