import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.OfficialAccountInterface;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeMap;
import java.util.TreeSet;

public class OfficialAccount implements OfficialAccountInterface {
    private final int ownerId;
    private final int id;
    private final String name;
    private final HashMap<Integer, PersonInterface> followers = new HashMap<>();
    private final HashMap<Integer, Integer> contributions = new HashMap<>();
    private final TreeMap<Integer, TreeSet<Integer>> contributors = new TreeMap<>();
    private final HashSet<Integer> articles = new HashSet<>();

    public OfficialAccount(int ownerId, int id, String name) {
        this.ownerId = ownerId;
        this.id = id;
        this.name = name;
    }

    public int getOwnerId() { return ownerId; }

    public int getId() { return id; }

    public void addFollower(PersonInterface person) {
        if (!followers.containsKey(person.getId())) {
            followers.put(person.getId(), person);
            contributions.put(person.getId(), 0);
            if (contributors.containsKey(0)) {
                contributors.get(0).add(person.getId());
            }
            else {
                TreeSet<Integer> set = new TreeSet<>();
                set.add(person.getId());
                contributors.put(0, set);
            }
        }
    }

    public boolean containsFollower(PersonInterface person) {
        return followers.containsKey(person.getId());
    }

    public void addArticle(PersonInterface person, int articleId) {
        if (!articles.contains(articleId)) {
            articles.add(articleId);

            // 更新所有关注者的接收列表
            for (PersonInterface p : followers.values()) {
                ((Person) p).addReceivedArticle(articleId);
            }

            // 增加贡献值
            int cnt = contributions.get(person.getId());
            contributions.put(person.getId(), cnt + 1);

            // 删除原cnt
            if (contributors.containsKey(cnt)) {
                contributors.get(cnt).remove(person.getId());
                if (contributors.get(cnt).isEmpty()) {
                    contributors.remove(cnt);
                }
            }
            if (contributors.containsKey(cnt + 1)) {
                contributors.get(cnt + 1).add(person.getId());
            }
            else {
                TreeSet<Integer> set = new TreeSet<>();
                set.add(person.getId());
                contributors.put(cnt + 1, set);
            }
        }
    }

    public boolean containsArticle(int id) {
        return articles.contains(id);
    }

    public void removeArticle(int id) {
        articles.remove(id);
    }

    public int getBestContributor() {
        return contributors.get(contributors.lastKey()).first();
    }

    // Helper method
    /***************** hw10 *****************/
    public void removeFollowerArticle(int articleId) {
        for (PersonInterface pi : followers.values()) {
            ((Person) pi).removeReceivedArticle(articleId);
        }
    }

    public void minusContribution(int contributorId) {
        int cnt = contributions.get(contributorId);
        contributions.put(contributorId, cnt - 1);

        // 删除原cnt
        if (contributors.containsKey(cnt)) {
            contributors.get(cnt).remove(contributorId);
            if (contributors.get(cnt).isEmpty()) {
                contributors.remove(cnt);
            }
        }
        if (contributors.containsKey(cnt - 1)) {
            contributors.get(cnt - 1).add(contributorId);
        }
        else {
            TreeSet<Integer> set = new TreeSet<>();
            set.add(contributorId);
            contributors.put(cnt - 1, set);
        }
    }
}