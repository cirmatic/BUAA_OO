class Message:
    def __init__(self, message_id, message_social_value, message_person1, message_person2=None, message_tag=None):
        if (message_person2 is None and message_tag is None) or (message_person2 is not None and message_tag is not None):
            raise ValueError("Exactly one of person2 or tag must be provided")
        if message_person1 is None:
            raise ValueError("person1 cannot be None")
        self.id = message_id
        self.social_value = message_social_value
        self.person1 = message_person1
        if message_person2 is not None:
            self.type = 0
            self.person2 = message_person2
            self.tag = None
        else:
            self.type = 1
            self.person2 = None
            self.tag = message_tag

    def get_type(self):
        return self.type

    def get_id(self):
        return self.id

    def get_social_value(self):
        return self.social_value

    def get_person1(self):
        return self.person1

    def get_person2(self):
        if self.type != 0:
            raise ValueError("person2 is not available for this message type")
        return self.person2

    def get_tag(self):
        if self.type != 1:
            raise ValueError("tag is not available for this message type")
        return self.tag

    def __eq__(self, other):
        if isinstance(other, Message):
            return self.id == other.id
        return False

    def __repr__(self):
        return f"Message(id={self.id}, type={self.type}, social_value={self.social_value})"


class RedEnvelopeMessage(Message):
    def __init__(self, message_id, lucky_money, message_person1, message_person2=None, message_tag=None):
        social_value = lucky_money * 5
        super().__init__(message_id, social_value, message_person1, message_person2, message_tag)
        self.money = lucky_money

    def get_money(self):
        return self.money


class ForwardMessage(Message):
    def __init__(self, message_id, article, message_person1, message_person2=None, message_tag=None):
        social_value = abs(article) % 200
        super().__init__(message_id, social_value, message_person1, message_person2, message_tag)
        self.article_id = article

    def get_article_id(self):
        return self.article_id


class EmojiMessage(Message):
    def __init__(self, message_id, emoji_number, message_person1, message_person2=None, message_tag=None):
        social_value = emoji_number
        super().__init__(message_id, social_value, message_person1, message_person2, message_tag)
        self.emoji_id = emoji_number

    def get_emoji_id(self):
        return self.emoji_id