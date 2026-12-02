package com.example.data.local

import com.example.model.BibleBookInfo
import com.example.model.BibleChapter
import com.example.model.BibleTranslation
import com.example.model.BibleVerseItem
import com.example.model.ReadingPlan
import com.example.model.ReadingPlanDay
import java.util.Calendar

object BibleCorpus {

    val translations: List<BibleTranslation> = BibleTranslation.entries

    val chapters: List<BibleChapter> = listOf(
        BibleChapter(
            book = "Genesis",
            chapter = 1,
            summary = "God creates the heavens, the earth, light, and humanity in His image.",
            verses = listOf(
                v(
                    book = "Genesis", chapter = 1, verse = 1,
                    web = "In the beginning, God created the heavens and the earth.",
                    bsb = "In the beginning God created the heavens and the earth.",
                    kjv = "In the beginning God created the heaven and the earth.",
                    asv = "In the beginning God created the heavens and the earth.",
                    bbe = "At the first God made the heaven and the earth.",
                    ylt = "In the beginning of God's preparing the heavens and the earth --",
                    dby = "In the beginning God created the heavens and the earth.",
                    dra = "In the beginning God created heaven, and earth."
                ),
                v(
                    book = "Genesis", chapter = 1, verse = 2,
                    web = "The earth was formless and empty. Darkness was on the surface of the deep and God's Spirit was hovering over the surface of the waters.",
                    bsb = "Now the earth was formless and void, and darkness was over the surface of the deep. And the Spirit of God was hovering over the surface of the waters.",
                    kjv = "And the earth was without form, and void; and darkness was upon the face of the deep. And the Spirit of God moved upon the face of the waters.",
                    asv = "And the earth was waste and void; and darkness was upon the face of the deep: and the Spirit of God moved upon the face of the waters.",
                    bbe = "And the earth was waste and without form; and it was dark on the face of the deep: and the Spirit of God was moving on the face of the waters.",
                    ylt = "the earth hath existed waste and void, and darkness is on the face of the deep, and the Spirit of God fluttering on the face of the waters,",
                    dby = "And the earth was waste and empty, and darkness was on the face of the deep, and the Spirit of God was hovering over the face of the waters.",
                    dra = "And the earth was void and empty, and darkness was upon the face of the deep; and the spirit of God moved over the waters."
                ),
                v(
                    book = "Genesis", chapter = 1, verse = 3,
                    web = "God said, \"Let there be light,\" and there was light.",
                    bsb = "And God said, \"Let there be light,\" and there was light.",
                    kjv = "And God said, Let there be light: and there was light.",
                    asv = "And God said, Let there be light: and there was light.",
                    bbe = "And God said, Let there be light: and there was light.",
                    ylt = "and God saith, 'Let light be;' and light is.",
                    dby = "And God said, Let there be light. And there was light.",
                    dra = "And God said: Be light made. And light was made."
                ),
                v(
                    book = "Genesis", chapter = 1, verse = 27,
                    web = "God created man in his own image. In God's image he created him; male and female he created them.",
                    bsb = "So God created man in His own image; in the image of God He created him; male and female He created them.",
                    kjv = "So God created man in his own image, in the image of God created he him; male and female created he them.",
                    asv = "And God created man in his own image, in the image of God created he him; male and female created he them.",
                    bbe = "And God made man in his image, in the image of God he made him: male and female he made them.",
                    ylt = "And God prepareth the man in His image; in the image of God He prepared him, a male and a female He prepared them.",
                    dby = "And God created Man in his image, in the image of God created he him; male and female created he them.",
                    dra = "And God created man to his own image: to the image of God he created him: male and female he created them."
                ),
                v(
                    book = "Genesis", chapter = 1, verse = 31,
                    web = "God saw everything that he had made, and, behold, it was very good. There was evening and there was morning, a sixth day.",
                    bsb = "And God looked upon all that He had made, and indeed, it was very good. And there was evening, and there was morning—the sixth day.",
                    kjv = "And God saw every thing that he had made, and, behold, it was very good. And the evening and the morning were the sixth day.",
                    asv = "And God saw everything that he had made, and, behold, it was very good. And there was evening and there was morning, the sixth day.",
                    bbe = "And God saw everything which he had made and it was very good. And there was evening and there was morning, the sixth day.",
                    ylt = "And God seeth all that He hath done, and lo, very good; and there is an evening, and there is a morning -- day the sixth.",
                    dby = "And God saw everything that he had made, and behold, it was very good. And there was evening, and there was morning -- the sixth day.",
                    dra = "And God saw all the things that he had made, and they were very good. And the evening and morning were the sixth day."
                )
            )
        ),
        BibleChapter(
            book = "Psalms",
            chapter = 23,
            summary = "The Lord is our caring Shepherd who restores our soul and walks with us.",
            verses = listOf(
                v(
                    book = "Psalms", chapter = 23, verse = 1,
                    web = "Yahweh is my shepherd; I shall lack nothing.",
                    bsb = "The LORD is my shepherd; I shall not want.",
                    kjv = "The LORD is my shepherd; I shall not want.",
                    asv = "Jehovah is my shepherd; I shall not want.",
                    bbe = "The Lord takes care of me as his sheep; I will not be without any good thing.",
                    ylt = "Jehovah is my shepherd, I do not lack,",
                    dby = "Jehovah is my shepherd; I shall not want.",
                    dra = "The Lord ruleth me: and I shall want nothing."
                ),
                v(
                    book = "Psalms", chapter = 23, verse = 2,
                    web = "He makes me lie down in green pastures. He leads me beside still waters.",
                    bsb = "He makes me lie down in green pastures; He leads me beside quiet waters.",
                    kjv = "He maketh me to lie down in green pastures: he leadeth me beside the still waters.",
                    asv = "He maketh me to lie down in green pastures; He leadeth me beside still waters.",
                    bbe = "He makes a resting-place for me in the green fields: he is my guide by the quiet waters.",
                    ylt = "In pastures of tender grass He causeth me to lie down, By quiet waters He doth lead me.",
                    dby = "He maketh me to lie down in green pastures; he leadeth me beside still waters.",
                    dra = "He hath set me in a place of pasture. He hath brought me up, on the water of refreshment:"
                ),
                v(
                    book = "Psalms", chapter = 23, verse = 3,
                    web = "He restores my soul. He guides me in the paths of righteousness for his name's sake.",
                    bsb = "He restores my soul; He guides me in the paths of righteousness for the sake of His name.",
                    kjv = "He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake.",
                    asv = "He restoreth my soul: He guideth me in the paths of righteousness for his name's sake.",
                    bbe = "He gives new life to my soul: he is my guide in the ways of righteousness because of his name.",
                    ylt = "My soul He refresheth, He leadeth me in paths of righteousness, For His name's sake,",
                    dby = "He restoreth my soul; he leadeth me in paths of righteousness for his name's sake.",
                    dra = "He hath converted my soul. He hath led me on the paths of justice, for his own name's sake."
                ),
                v(
                    book = "Psalms", chapter = 23, verse = 4,
                    web = "Even though I walk through the valley of the shadow of death, I will fear no evil, for you are with me. Your rod and your staff, they comfort me.",
                    bsb = "Even though I walk through the valley of the shadow of death, I will fear no evil, for You are with me; Your rod and Your staff, they comfort me.",
                    kjv = "Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff they comfort me.",
                    asv = "Yea, though I walk through the valley of the shadow of death, I will fear no evil; for thou art with me; Thy rod and thy staff, they comfort me.",
                    bbe = "Yes, though I go through the valley of deep shade, I will have no fear of evil; for you are with me, your rod and your support are my comfort.",
                    ylt = "Also -- when I walk in a valley of death-shade, I fear not evil, for Thou art with me, Thy rod and Thy staff -- they comfort me.",
                    dby = "Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff, they comfort me.",
                    dra = "For though I should walk in the midst of the shadow of death, I will fear no evils, for thou art with me. Thy rod and thy staff, they have comforted me."
                ),
                v(
                    book = "Psalms", chapter = 23, verse = 5,
                    web = "You prepare a table before me in the presence of my enemies. You anoint my head with oil. My cup runs over.",
                    bsb = "You prepare a table before me in the presence of my enemies. You anoint my head with oil; my cup overflows.",
                    kjv = "Thou preparest a table before me in the presence of mine enemies: thou anointest my head with oil; my cup runneth over.",
                    asv = "Thou preparest a table before me in the presence of mine enemies: Thou hast anointed my head with oil; My cup runneth over.",
                    bbe = "You make ready a table for me in front of my haters: you put oil on my head; my cup is overflowing.",
                    ylt = "Thou arrangest before me a table, Over-against my adversaries, Thou hast anointed with oil my head, My cup is full!",
                    dby = "Thou preparest a table before me in the presence of mine enemies; thou anointest my head with oil; my cup runneth over.",
                    dra = "Thou hast prepared a table before me against them that afflict me. Thou hast anointed my head with oil; and my chalice which inebriateth me, how goodly is it!"
                ),
                v(
                    book = "Psalms", chapter = 23, verse = 6,
                    web = "Surely goodness and loving kindness shall follow me all the days of my life, and I will dwell in Yahweh's house forever.",
                    bsb = "Surely goodness and mercy will follow me all the days of my life, and I will dwell in the house of the LORD forever.",
                    kjv = "Surely goodness and mercy shall follow me all the days of my life: and I will dwell in the house of the LORD for ever.",
                    asv = "Surely goodness and lovingkindness shall follow me all the days of my life; And I shall dwell in the house of Jehovah for ever.",
                    bbe = "Truly, blessing and mercy will be with me all the days of my life; and I will have a place in the house of the Lord for ever.",
                    ylt = "Only -- goodness and kindness pursue me, All the days of my life, And my dwelling is in the house of Jehovah, For a length of days!",
                    dby = "Surely goodness and loving-kindness shall follow me all the days of my life; and I will dwell in the house of Jehovah for the length of the days.",
                    dra = "And thy mercy will follow me all the days of my life. And that I may dwell in the house of the Lord unto length of days."
                )
            )
        ),
        BibleChapter(
            book = "Psalms",
            chapter = 91,
            summary = "Resting safely in the shelter and faithful protection of the Most High.",
            verses = listOf(
                v(
                    book = "Psalms", chapter = 91, verse = 1,
                    web = "He who dwells in the secret place of the Most High will rest in the shadow of the Almighty.",
                    bsb = "He who dwells in the shelter of the Most High will abide in the shadow of the Almighty.",
                    kjv = "He that dwelleth in the secret place of the most High shall abide under the shadow of the Almighty.",
                    asv = "He that dwelleth in the secret place of the Most High Shall abide under the shadow of the Almighty.",
                    bbe = "Happy is he whose resting-place is in the secret of the Most High, and whose soul is under the shade of the Ruler of all.",
                    ylt = "He who is dwelling In the secret place of the Most High, In the shade of the Mighty lodgeth habitually,",
                    dby = "He that dwelleth in the secret place of the Most High shall abide under the shadow of the Almighty.",
                    dra = "He that dwelleth in the aid of the most High, shall abide under the protection of the God of Jacob."
                ),
                v(
                    book = "Psalms", chapter = 91, verse = 2,
                    web = "I will say of Yahweh, \"He is my refuge and my fortress; my God, in whom I trust.\"",
                    bsb = "I will say to the LORD, \"You are my refuge and my fortress, my God, in whom I trust.\"",
                    kjv = "I will say of the LORD, He is my refuge and my fortress: my God; in him will I trust.",
                    asv = "I will say of Jehovah, He is my refuge and my fortress; My God, in whom I trust.",
                    bbe = "I will say of the Lord, He is my safe place and my tower of strength: he is my God, in him is my hope.",
                    ylt = "He is saying of Jehovah, 'My refuge, and my bulwark, my God, I trust in Him,'",
                    dby = "I say of Jehovah, My refuge and my fortress; my God, in him will I trust.",
                    dra = "He shall say to the Lord: Thou art my protector, and my refuge: my God, in him will I trust."
                ),
                v(
                    book = "Psalms", chapter = 91, verse = 4,
                    web = "He will cover you with his feathers. Under his wings you will take refuge. His faithfulness is your shield and rampart.",
                    bsb = "He will cover you with His feathers; under His wings you will find refuge; His faithfulness is a shield and rampart.",
                    kjv = "He shall cover thee with his feathers, and under his wings shalt thou trust: his truth shall be thy shield and buckler.",
                    asv = "He will cover thee with his pinions, And under his wings shalt thou take refuge: His truth is a shield and a buckler.",
                    bbe = "You will be covered by his feathers; under his wings you will be safe: his good faith will be your breastplate.",
                    ylt = "With His pinion He covereth thee over, And under His wings thou dost trust, A shield and buckler is His truth.",
                    dby = "He shall cover thee with his feathers, and under his wings shalt thou find refuge: his truth is a shield and buckler.",
                    dra = "He will overshadow thee with his shoulders: and under his wings thou shalt trust. His truth shall compass thee with a shield:"
                ),
                v(
                    book = "Psalms", chapter = 91, verse = 11,
                    web = "For he will put his angels in charge of you, to guard you in all your ways.",
                    bsb = "For He will command His angels concerning you to guard you in all your ways.",
                    kjv = "For he shall give his angels charge over thee, to keep thee in all thy ways.",
                    asv = "For he will give his angels charge over thee, To keep thee in all thy ways.",
                    bbe = "For he will give his angels orders to take care of you in all your ways.",
                    ylt = "For His messengers He chargeth for thee, To keep thee in all thy ways,",
                    dby = "For he shall give his angels charge concerning thee, to keep thee in all thy ways:",
                    dra = "For he hath given his angels charge over thee; to keep thee in all thy ways."
                )
            )
        ),
        BibleChapter(
            book = "Proverbs",
            chapter = 3,
            summary = "Trusting God with all our heart and walking in wisdom and peace.",
            verses = listOf(
                v(
                    book = "Proverbs", chapter = 3, verse = 5,
                    web = "Trust in Yahweh with all your heart, and don't lean on your own understanding.",
                    bsb = "Trust in the LORD with all your heart, and lean not on your own understanding;",
                    kjv = "Trust in the LORD with all thine heart; and lean not unto thine own understanding.",
                    asv = "Trust in Jehovah with all thy heart, And lean not upon thine own understanding:",
                    bbe = "Put all your hope in the Lord, not looking to your reason for support.",
                    ylt = "Trust unto Jehovah with all thy heart, And unto thine own understanding lean not.",
                    dby = "Confide in Jehovah with all thy heart, and lean not unto thine own intelligence;",
                    dra = "Have confidence in the Lord with all thy heart, and lean not upon thy own prudence."
                ),
                v(
                    book = "Proverbs", chapter = 3, verse = 6,
                    web = "In all your ways acknowledge him, and he will make your paths straight.",
                    bsb = "in all your ways acknowledge Him, and He will make your paths straight.",
                    kjv = "In all thy ways acknowledge him, and he shall direct thy paths.",
                    asv = "In all thy ways acknowledge him, And he will direct thy paths.",
                    bbe = "In all your ways give ear to him, and he will make straight your footsteps.",
                    ylt = "In all thy ways know thou Him, And He doth make straight thy paths.",
                    dby = "in all thy ways acknowledge him, and he will make plain thy paths.",
                    dra = "In all thy ways think on him, and he will direct thy steps."
                ),
                v(
                    book = "Proverbs", chapter = 3, verse = 9,
                    web = "Honor Yahweh with your substance, with the first fruits of all your increase.",
                    bsb = "Honor the LORD with your wealth and with the firstfruits of all your harvest;",
                    kjv = "Honour the LORD with thy substance, and with the firstfruits of all thine increase:",
                    asv = "Honor Jehovah with thy substance, And with the first-fruits of all thine increase:",
                    bbe = "Give honour to the Lord with your wealth, and with the first-fruits of all your increase:",
                    ylt = "Honour Jehovah from thy substance, And from the beginning of all thine increase;",
                    dby = "Honour Jehovah with thy substance, and with the firstfruits of all thine increase;",
                    dra = "Honour the Lord with thy substance, and give him of the first of all thy fruits:"
                )
            )
        ),
        BibleChapter(
            book = "Isaiah",
            chapter = 40,
            summary = "Comfort for God's people and renewed strength for those who wait on the Lord.",
            verses = listOf(
                v(
                    book = "Isaiah", chapter = 40, verse = 28,
                    web = "Haven't you known? Haven't you heard? The everlasting God, Yahweh, the Creator of the ends of the earth, doesn't faint. He isn't weary. His understanding is unsearchable.",
                    bsb = "Do you not know? Have you not heard? The LORD is the everlasting God, the Creator of the ends of the earth. He will not grow tired or weary; His understanding is beyond searching out.",
                    kjv = "Hast thou not known? hast thou not heard, that the everlasting God, the LORD, the Creator of the ends of the earth, fainteth not, neither is weary? there is no searching of his understanding.",
                    asv = "Hast thou not known? hast thou not heard? The everlasting God, Jehovah, the Creator of the ends of the earth, fainteth not, neither is weary; there is no searching of his understanding.",
                    bbe = "Have you no knowledge of it? has it not come to your ears? The eternal God, the Lord, the Maker of the ends of the earth, is never feeble or tired; there is no searching out of his wisdom.",
                    ylt = "Hast thou not known? hast thou not heard? The God of the age -- Jehovah, Preparer of the ends of the earth, Is not wearied nor fatigued, There is no searching of His understanding.",
                    dby = "Dost thou not know, hast thou not heard, that the everlasting God, Jehovah, the Creator of the ends of the earth, fainteth not, nor is weary? There is no searching of his understanding.",
                    dra = "Knowest thou not, or hast thou not heard? the Lord is the everlasting God, who hath created the ends of the earth: he shall not faint, nor labour, neither is there any searching out of his wisdom."
                ),
                v(
                    book = "Isaiah", chapter = 40, verse = 29,
                    web = "He gives power to the weak. He increases the strength of him who has no might.",
                    bsb = "He gives power to the faint and increases the strength of the weak.",
                    kjv = "He giveth power to the faint; and to them that have no might he increaseth strength.",
                    asv = "He giveth power to the faint; and to him that hath no might he increaseth strength.",
                    bbe = "He gives power to the feeble, and to him who has no strength he gives much force.",
                    ylt = "He is giving to the weary power, And to those not strong he increaseth might.",
                    dby = "He giveth power to the faint; and to him that hath no might he increaseth strength.",
                    dra = "It is he that giveth strength to the weary, and increaseth force and might to them that are not."
                ),
                v(
                    book = "Isaiah", chapter = 40, verse = 31,
                    web = "But those who wait for Yahweh will renew their strength. They will mount up with wings like eagles. They will run, and not be weary. They will walk, and not faint.",
                    bsb = "But those who wait upon the LORD will renew their strength; they will mount up with wings like eagles; they will run and not grow weary; they will walk and not faint.",
                    kjv = "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint.",
                    asv = "But they that wait for Jehovah shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; they shall walk, and not faint.",
                    bbe = "But those who are waiting for the Lord will have new strength; they will get wings like eagles: running, they will not be tired, and walking, they will have no weariness.",
                    ylt = "And those expecting Jehovah pass to power, They raise up the pinion as eagles, They run and are not fatigued, They go on and do not faint!",
                    dby = "but they that wait upon Jehovah shall renew their strength: they shall mount up with wings as eagles; they shall run, and not be weary; they shall walk, and not faint.",
                    dra = "But they that hope in the Lord shall renew their strength, they shall take wings as eagles, they shall run and not be weary, they shall walk and not faint."
                )
            )
        ),
        BibleChapter(
            book = "Matthew",
            chapter = 5,
            summary = "The Beatitudes and Jesus' call to be salt and light in the world.",
            verses = listOf(
                v(
                    book = "Matthew", chapter = 5, verse = 3,
                    web = "\"Blessed are the poor in spirit, for theirs is the Kingdom of Heaven.\"",
                    bsb = "\"Blessed are the poor in spirit, for theirs is the kingdom of heaven.\"",
                    kjv = "\"Blessed are the poor in spirit: for theirs is the kingdom of heaven.\"",
                    asv = "\"Blessed are the poor in spirit: for theirs is the kingdom of heaven.\"",
                    bbe = "Happy are the poor in spirit: for the kingdom of heaven is theirs.",
                    ylt = "'Happy the poor in spirit -- because theirs is the reign of the heavens.",
                    dby = "Blessed are the poor in spirit, for theirs is the kingdom of the heavens.",
                    dra = "Blessed are the poor in spirit: for theirs is the kingdom of heaven."
                ),
                v(
                    book = "Matthew", chapter = 5, verse = 6,
                    web = "\"Blessed are those who hunger and thirst after righteousness, for they shall be filled.\"",
                    bsb = "\"Blessed are those who hunger and thirst for righteousness, for they will be filled.\"",
                    kjv = "\"Blessed are they which do hunger and thirst after righteousness: for they shall be filled.\"",
                    asv = "\"Blessed are they that hunger and thirst after righteousness: for they shall be filled.\"",
                    bbe = "Happy are they whose heart's desire is for righteousness: for they will have their desire.",
                    ylt = "'Happy those hungering and thirsting for righteousness -- because they shall be filled.",
                    dby = "Blessed are they who hunger and thirst after righteousness, for they shall be filled.",
                    dra = "Blessed are they that hunger and thirst after justice: for they shall have their fill."
                ),
                v(
                    book = "Matthew", chapter = 5, verse = 9,
                    web = "\"Blessed are the peacemakers, for they shall be called children of God.\"",
                    bsb = "\"Blessed are the peacemakers, for they will be called sons of God.\"",
                    kjv = "\"Blessed are the peacemakers: for they shall be called the children of God.\"",
                    asv = "\"Blessed are the peacemakers: for they shall be called sons of God.\"",
                    bbe = "Happy are the peacemakers: for they will be named sons of God.",
                    ylt = "'Happy the peacemakers -- because they shall be called Sons of God.",
                    dby = "Blessed are the peace-makers, for they shall be called sons of God.",
                    dra = "Blessed are the peacemakers: for they shall be called children of God."
                ),
                v(
                    book = "Matthew", chapter = 5, verse = 14,
                    web = "\"You are the light of the world. A city located on a hill can't be hidden.\"",
                    bsb = "\"You are the light of the world. A city on a hill cannot be hidden.\"",
                    kjv = "\"Ye are the light of the world. A city that is set on an hill cannot be hid.\"",
                    asv = "\"Ye are the light of the world. A city set on a hill cannot be hid.\"",
                    bbe = "You are the light of the world. A town on a hill may not be kept secret.",
                    ylt = "'Ye are the light of the world, a city set upon a mount is not able to be hid;",
                    dby = "Ye are the light of the world: a city situated on the top of a mountain cannot be hid.",
                    dra = "You are the light of the world. A city seated on a mountain cannot be hid."
                ),
                v(
                    book = "Matthew", chapter = 5, verse = 16,
                    web = "\"Even so, let your light shine before men, that they may see your good works and glorify your Father who is in heaven.\"",
                    bsb = "\"In the same way, let your light shine before men, that they may see your good deeds and glorify your Father in heaven.\"",
                    kjv = "\"Let your light so shine before men, that they may see your good works, and glorify your Father which is in heaven.\"",
                    asv = "\"Even so let your light shine before men; that they may see your good works, and glorify your Father who is in heaven.\"",
                    bbe = "Even so let your light be shining before men, so that they may see your good works and give glory to your Father in heaven.",
                    ylt = "so let your light shine before men, that they may see your good works, and may glorify your Father who is in the heavens.",
                    dby = "Let your light thus shine before men, so that they may see your upright works, and glorify your Father who is in the heavens.",
                    dra = "So let your light shine before men, that they may see your good works, and glorify your Father who is in heaven."
                )
            )
        ),
        BibleChapter(
            book = "Matthew",
            chapter = 6,
            summary = "The Lord's Prayer and seeking first the Kingdom of God without anxiety.",
            verses = listOf(
                v(
                    book = "Matthew", chapter = 6, verse = 9,
                    web = "\"Pray like this: 'Our Father in heaven, may your name be kept holy.'\"",
                    bsb = "\"So then, this is how you should pray: 'Our Father in heaven, hallowed be Your name.'\"",
                    kjv = "\"After this manner therefore pray ye: Our Father which art in heaven, Hallowed be thy name.\"",
                    asv = "\"After this manner therefore pray ye: Our Father who art in heaven, Hallowed be thy name.\"",
                    bbe = "So this is the way you are to make prayer: Our Father in heaven, may your name be kept holy.",
                    ylt = "'Thus therefore pray ye: Our Father who art in the heavens! hallowed be Thy name.",
                    dby = "Thus therefore pray ye: Our Father who art in the heavens, let thy name be sanctified,",
                    dra = "Thus therefore shall you pray: Our Father who art in heaven, hallowed be thy name."
                ),
                v(
                    book = "Matthew", chapter = 6, verse = 10,
                    web = "\"May your Kingdom come. May your will be done on earth as it is in heaven.\"",
                    bsb = "\"Your kingdom come, Your will be done, on earth as it is in heaven.\"",
                    kjv = "\"Thy kingdom come. Thy will be done in earth, as it is in heaven.\"",
                    asv = "\"Thy kingdom come. Thy will be done, as in heaven, so on earth.\"",
                    bbe = "Let your kingdom come. Let your pleasure be done, as in heaven, so on earth.",
                    ylt = "Thy reign come: Thy will come to pass, as in heaven also on the earth.",
                    dby = "let thy kingdom come, let thy will be done as in heaven so upon the earth;",
                    dra = "Thy kingdom come. Thy will be done on earth as it is in heaven."
                ),
                v(
                    book = "Matthew", chapter = 6, verse = 33,
                    web = "\"But seek first God's Kingdom and his righteousness; and all these things will be given to you as well.\"",
                    bsb = "\"But seek first the kingdom of God and His righteousness, and all these things will be added unto you.\"",
                    kjv = "\"But seek ye first the kingdom of God, and his righteousness; and all these things shall be added unto you.\"",
                    asv = "\"But seek ye first his kingdom, and his righteousness; and all these things shall be added unto you.\"",
                    bbe = "But let your first care be for his kingdom and his righteousness; and all these other things will be given to you in addition.",
                    ylt = "but seek ye first the reign of God and His righteousness, and all these shall be added to you.",
                    dby = "But seek ye first the kingdom of God and his righteousness, and all these things shall be added unto you.",
                    dra = "Seek ye therefore first the kingdom of God, and his justice, and all these things shall be added unto you."
                )
            )
        ),
        BibleChapter(
            book = "John",
            chapter = 1,
            summary = "In the beginning was the Word, and the Word became flesh and dwelt among us.",
            verses = listOf(
                v(
                    book = "John", chapter = 1, verse = 1,
                    web = "In the beginning was the Word, and the Word was with God, and the Word was God.",
                    bsb = "In the beginning was the Word, and the Word was with God, and the Word was God.",
                    kjv = "In the beginning was the Word, and the Word was with God, and the Word was God.",
                    asv = "In the beginning was the Word, and the Word was with God, and the Word was God.",
                    bbe = "From the first he was the Word, and the Word was in relation with God and was God.",
                    ylt = "In the beginning was the Word, and the Word was with God, and the Word was God;",
                    dby = "In the beginning was the Word, and the Word was with God, and the Word was God.",
                    dra = "In the beginning was the Word, and the Word was with God, and the Word was God."
                ),
                v(
                    book = "John", chapter = 1, verse = 4,
                    web = "In him was life, and the life was the light of men.",
                    bsb = "In Him was life, and that life was the light of men.",
                    kjv = "In him was life; and the life was the light of men.",
                    asv = "In him was life; and the life was the light of men.",
                    bbe = "In him was life; and that life was the light of men.",
                    ylt = "in him was life, and the life was the light of men,",
                    dby = "In him was life, and the life was the light of men.",
                    dra = "In him was life, and the life was the light of men."
                ),
                v(
                    book = "John", chapter = 1, verse = 5,
                    web = "The light shines in the darkness, and the darkness hasn't overcome it.",
                    bsb = "The Light shines in the darkness, and the darkness has not overcome it.",
                    kjv = "And the light shineth in darkness; and the darkness comprehended it not.",
                    asv = "And the light shineth in the darkness; and the darkness apprehended it not.",
                    bbe = "And the light goes on shining in the dark; it is not overcome by the dark.",
                    ylt = "and the light in the darkness did shine, and the darkness did not perceive it.",
                    dby = "And the light appears in darkness, and the darkness apprehended it not.",
                    dra = "And the light shineth in darkness, and the darkness did not comprehend it."
                ),
                v(
                    book = "John", chapter = 1, verse = 14,
                    web = "The Word became flesh and lived among us. We saw his glory, such glory as of the only born Son of the Father, full of grace and truth.",
                    bsb = "The Word became flesh and made His dwelling among us. We have seen His glory, the glory of the one and only Son from the Father, full of grace and truth.",
                    kjv = "And the Word was made flesh, and dwelt among us, (and we beheld his glory, the glory as of the only begotten of the Father,) full of grace and truth.",
                    asv = "And the Word became flesh, and dwelt among us (and we beheld his glory, glory as of the only begotten from the Father), full of grace and truth.",
                    bbe = "And so the Word became flesh and took a place among us for a time; and we saw his glory -- such glory as is given to an only son by his father -- saw it to be true and full of grace.",
                    ylt = "And the Word became flesh, and did tabernacle among us, and we beheld his glory, glory as of an only begotten of a father, full of grace and truth.",
                    dby = "And the Word became flesh, and dwelt among us (and we have contemplated his glory, a glory as of an only-begotten with a father), full of grace and truth;",
                    dra = "And the Word was made flesh, and dwelt among us, (and we saw his glory, the glory as it were of the only begotten of the Father,) full of grace and truth."
                )
            )
        ),
        BibleChapter(
            book = "John",
            chapter = 3,
            summary = "God's boundless love in giving His Son so that believers have eternal life.",
            verses = listOf(
                v(
                    book = "John", chapter = 3, verse = 16,
                    web = "For God so loved the world, that he gave his only born Son, that whoever believes in him should not perish, but have eternal life.",
                    bsb = "For God so loved the world that He gave His one and only Son, that everyone who believes in Him shall not perish but have eternal life.",
                    kjv = "For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life.",
                    asv = "For God so loved the world, that he gave his only begotten Son, that whosoever believeth on him should not perish, but have eternal life.",
                    bbe = "For God had such love for the world that he gave his only Son, so that whoever has faith in him may not come to destruction but have eternal life.",
                    ylt = "for God did so love the world, that His Son -- the only begotten -- He gave, that every one who is believing in him may not perish, but may have life age-during.",
                    dby = "For God so loved the world, that he gave his only-begotten Son, that whosoever believes on him may not perish, but have life eternal.",
                    dra = "For God so loved the world, as to give his only begotten Son; that whosoever believeth in him, may not perish, but may have life everlasting."
                ),
                v(
                    book = "John", chapter = 3, verse = 17,
                    web = "For God didn't send his Son into the world to judge the world, but that the world should be saved through him.",
                    bsb = "For God did not send His Son into the world to condemn the world, but to save the world through Him.",
                    kjv = "For God sent not his Son into the world to condemn the world; but that the world through him might be saved.",
                    asv = "For God sent not the Son into the world to judge the world; but that the world should be saved through him.",
                    bbe = "God did not send his Son into the world to be judge of the world; he sent him so that the world might have salvation through him.",
                    ylt = "For God did not send His Son to the world that he may judge the world, but that the world may be saved through him;",
                    dby = "For God has not sent his Son into the world that he may judge the world, but that the world may be saved through him.",
                    dra = "For God sent not his Son into the world, to judge the world, but that the world may be saved by him."
                )
            )
        ),
        BibleChapter(
            book = "John",
            chapter = 14,
            summary = "Jesus is the way, the truth, and the life, promising His peace and the Holy Spirit.",
            verses = listOf(
                v(
                    book = "John", chapter = 14, verse = 1,
                    web = "\"Don't let your heart be troubled. Believe in God. Believe also in me.\"",
                    bsb = "\"Do not let your hearts be troubled. You believe in God; believe in Me as well.\"",
                    kjv = "\"Let not your heart be troubled: ye believe in God, believe also in me.\"",
                    asv = "\"Let not your heart be troubled: believe in God, believe also in me.\"",
                    bbe = "Let not your heart be troubled: have faith in God and have faith in me.",
                    ylt = "'Let not your heart be troubled, believe in God, also in me believe;",
                    dby = "Let not your heart be troubled; ye believe on God, believe also on me.",
                    dra = "Let not your heart be troubled. You believe in God, believe also in me."
                ),
                v(
                    book = "John", chapter = 14, verse = 6,
                    web = "Jesus said to him, \"I am the way, the truth, and the life. No one comes to the Father, except through me.\"",
                    bsb = "Jesus answered, \"I am the way and the truth and the life. No one comes to the Father except through Me.\"",
                    kjv = "Jesus saith unto him, I am the way, the truth, and the life: no man cometh unto the Father, but by me.",
                    asv = "Jesus saith unto him, I am the way, and the truth, and the life: no one cometh unto the Father, but by me.",
                    bbe = "Jesus said to him, I am the true and living way: no one comes to the Father but by me.",
                    ylt = "Jesus saith to him, 'I am the way, and the truth, and the life, no one doth come unto the Father, if not through me;",
                    dby = "Jesus says to him, I am the way, and the truth, and the life. No one comes to the Father unless by me.",
                    dra = "Jesus saith to him: I am the way, and the truth, and the life. No man cometh to the Father, but by me."
                ),
                v(
                    book = "John", chapter = 14, verse = 27,
                    web = "\"Peace I leave with you. My peace I give to you; not as the world gives, I give to you. Don't let your heart be troubled, neither let it be fearful.\"",
                    bsb = "\"Peace I leave with you; My peace I give to you. I do not give to you as the world gives. Do not let your hearts be troubled; do not be afraid.\"",
                    kjv = "\"Peace I leave with you, my peace I give unto you: not as the world giveth, give I unto you. Let not your heart be troubled, neither let it be afraid.\"",
                    asv = "\"Peace I leave with you; my peace I give unto you: not as the world giveth, give I unto you. Let not your heart be troubled, neither let it be fearful.\"",
                    bbe = "May peace be with you; my peace I give to you: I give it not as the world gives. Let not your heart be troubled or full of fear.",
                    ylt = "'Peace I leave to you; my peace I give to you, not according as the world doth give do I give to you; let not your heart be troubled, nor let it be afraid;",
                    dby = "I leave peace with you; I give my peace to you: not as the world gives do I give to you. Let not your heart be troubled, neither let it fear.",
                    dra = "Peace I leave with you, my peace I give unto you: not as the world giveth, do I give unto you. Let not your heart be troubled, nor let it be afraid."
                )
            )
        ),
        BibleChapter(
            book = "Romans",
            chapter = 8,
            summary = "No condemnation in Christ, all things working for good, and inseparable love.",
            verses = listOf(
                v(
                    book = "Romans", chapter = 8, verse = 1,
                    web = "There is therefore now no condemnation to those who are in Christ Jesus, who don't walk according to the flesh, but according to the Spirit.",
                    bsb = "Therefore, there is now no condemnation for those who are in Christ Jesus.",
                    kjv = "There is therefore now no condemnation to them which are in Christ Jesus, who walk not after the flesh, but after the Spirit.",
                    asv = "There is therefore now no condemnation to them that are in Christ Jesus.",
                    bbe = "For this cause those who are in Christ Jesus will not be judged as sinners.",
                    ylt = "There is, then, now no condemnation to those in Christ Jesus, who walk not according to the flesh, but according to the Spirit;",
                    dby = "There is then now no condemnation to those in Christ Jesus.",
                    dra = "There is now therefore no condemnation to them that are in Christ Jesus, who walk not according to the flesh."
                ),
                v(
                    book = "Romans", chapter = 8, verse = 28,
                    web = "We know that all things work together for good for those who love God, for those who are called according to his purpose.",
                    bsb = "And we know that God works all things together for the good of those who love Him, who are called according to His purpose.",
                    kjv = "And we know that all things work together for good to them that love God, to them who are the called according to his purpose.",
                    asv = "And we know that to them that love God all things work together for good, even to them that are called according to his purpose.",
                    bbe = "And we are conscious that all things are working together for good to those who have love for God, and have been marked out by his purpose.",
                    ylt = "And we have known that to those loving God all things do work together for good, to those who are called according to purpose;",
                    dby = "But we do know that all things work together for good to those who love God, to those who are called according to purpose.",
                    dra = "And we know that to them that love God, all things work together unto good, to such as, according to his purpose, are called to be saints."
                ),
                v(
                    book = "Romans", chapter = 8, verse = 38,
                    web = "For I am persuaded that neither death, nor life, nor angels, nor principalities, nor things present, nor things to come, nor powers,",
                    bsb = "For I am convinced that neither death nor life, neither angels nor principalities, neither the present nor the future, nor any powers,",
                    kjv = "For I am persuaded, that neither death, nor life, nor angels, nor principalities, nor powers, nor things present, nor things to come,",
                    asv = "For I am persuaded, that neither death, nor life, nor angels, nor principalities, nor things present, nor things to come, nor powers,",
                    bbe = "For I am certain that not death, or life, or angels, or rulers, or things present, or things to come, or powers,",
                    ylt = "for I am persuaded that neither death, nor life, nor messengers, nor principalities, nor powers, nor things present, nor things about to be,",
                    dby = "For I am persuaded that neither death, nor life, nor angels, nor principalities, nor things present, nor things to come, nor powers,",
                    dra = "For I am sure that neither death, nor life, nor angels, nor principalities, nor powers, nor things present, nor things to come, nor might,"
                ),
                v(
                    book = "Romans", chapter = 8, verse = 39,
                    web = "nor height, nor depth, nor any other created thing will be able to separate us from God's love which is in Christ Jesus our Lord.",
                    bsb = "neither height nor depth, nor anything else in all creation, will be able to separate us from the love of God that is in Christ Jesus our Lord.",
                    kjv = "nor height, nor depth, nor any other creature, shall be able to separate us from the love of God, which is in Christ Jesus our Lord.",
                    asv = "nor height, nor depth, nor any other creature, shall be able to separate us from the love of God, which is in Christ Jesus our Lord.",
                    bbe = "Or things on high, or things under the earth, or anything which is made, will be able to come between us and the love of God which is in Christ Jesus our Lord.",
                    ylt = "nor height, nor depth, nor any other created thing, shall be able to separate us from the love of God, that is in Christ Jesus our Lord.",
                    dby = "nor height, nor depth, nor any other creature, shall be able to separate us from the love of God, which is in Christ Jesus our Lord.",
                    dra = "Nor height, nor depth, nor any other creature, shall be able to separate us from the love of God, which is in Christ Jesus our Lord."
                )
            )
        ),
        BibleChapter(
            book = "1 Corinthians",
            chapter = 13,
            summary = "The timeless portrait of Christlike agape love—patient, kind, and enduring.",
            verses = listOf(
                v(
                    book = "1 Corinthians", chapter = 13, verse = 4,
                    web = "Love is patient and is kind. Love doesn't envy. Love doesn't brag, is not proud,",
                    bsb = "Love is patient, love is kind. It does not envy, it does not boast, it is not proud.",
                    kjv = "Charity suffereth long, and is kind; charity envieth not; charity vaunteth not itself, is not puffed up,",
                    asv = "Love suffereth long, and is kind; love envieth not; love vaunteth not itself, is not puffed up,",
                    bbe = "Love is never tired of waiting; love is kind; love has no envy; love has no high opinion of itself, love has no pride;",
                    ylt = "The love is long-suffering, it is kind, the love doth not envy, the love doth not vaunt itself, is not puffed up,",
                    dby = "Love has long patience, is kind; love is not emulous of others; love is not insolent and rash, is not puffed up,",
                    dra = "Charity is patient, is kind: charity envieth not, dealeth not perversely; is not puffed up;"
                ),
                v(
                    book = "1 Corinthians", chapter = 13, verse = 7,
                    web = "bears all things, believes all things, hopes all things, and endures all things.",
                    bsb = "It bears all things, believes all things, hopes all things, endures all things.",
                    kjv = "beareth all things, believeth all things, hopeth all things, endureth all things.",
                    asv = "beareth all things, believeth all things, hopeth all things, endureth all things.",
                    bbe = "Takes everything without trouble, has faith in all things, hopes all things, is strong to undergo all things.",
                    ylt = "all things it beareth, all it believeth, all it hopeth, all it endureth.",
                    dby = "bears all things, believes all things, hopes all things, endures all things.",
                    dra = "Beareth all things, believeth all things, hopeth all things, endureth all things."
                ),
                v(
                    book = "1 Corinthians", chapter = 13, verse = 13,
                    web = "But now faith, hope, and love remain—these three. The greatest of these is love.",
                    bsb = "And now these three remain: faith, hope, and love; but the greatest of these is love.",
                    kjv = "And now abideth faith, hope, charity, these three; but the greatest of these is charity.",
                    asv = "But now abideth faith, hope, love, these three; and the greatest of these is love.",
                    bbe = "But now we still have faith, hope, love, these three; and the greatest of these is love.",
                    ylt = "and now there doth remain faith, hope, love -- these three; and the greatest of these is love.",
                    dby = "And now abide faith, hope, love; these three things; and the greater of these is love.",
                    dra = "And now there remain faith, hope, and charity, these three: but the greatest of these is charity."
                )
            )
        ),
        BibleChapter(
            book = "Philippians",
            chapter = 4,
            summary = "Rejoicing always, praying with thanksgiving, and finding peace and strength in Christ.",
            verses = listOf(
                v(
                    book = "Philippians", chapter = 4, verse = 4,
                    web = "Rejoice in the Lord always! Again I will say, \"Rejoice!\"",
                    bsb = "Rejoice in the Lord always. I will say it again: Rejoice!",
                    kjv = "Rejoice in the Lord alway: and again I say, Rejoice.",
                    asv = "Rejoice in the Lord always: again I will say, Rejoice.",
                    bbe = "Be glad in the Lord at all times: again I say, Be glad.",
                    ylt = "Rejoice in the Lord always; again I will say, rejoice!",
                    dby = "Rejoice in the Lord always: again I will say, Rejoice.",
                    dra = "Rejoice in the Lord always; again, I say, rejoice."
                ),
                v(
                    book = "Philippians", chapter = 4, verse = 6,
                    web = "In nothing be anxious, but in everything, by prayer and petition with thanksgiving, let your requests be made known to God.",
                    bsb = "Be anxious for nothing, but in everything, by prayer and petition, with thanksgiving, present your requests to God.",
                    kjv = "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God.",
                    asv = "In nothing be anxious; but in everything by prayer and supplication with thanksgiving let your requests be made known unto God.",
                    bbe = "Have no cares; but in everything with prayer and praise put your requests before God.",
                    ylt = "for nothing be anxious, but in everything by prayer, and by supplication, with thanksgiving, let your requests be made known unto God;",
                    dby = "Be careful about nothing; but in everything, by prayer and supplication with thanksgiving, let your requests be made known to God;",
                    dra = "Be nothing solicitous; but in every thing, by prayer and supplication, with thanksgiving, let your petitions be made known to God."
                ),
                v(
                    book = "Philippians", chapter = 4, verse = 7,
                    web = "And the peace of God, which surpasses all understanding, will guard your hearts and your thoughts in Christ Jesus.",
                    bsb = "And the peace of God, which surpasses all understanding, will guard your hearts and your minds in Christ Jesus.",
                    kjv = "And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus.",
                    asv = "And the peace of God, which passeth all understanding, shall guard your hearts and your thoughts in Christ Jesus.",
                    bbe = "And the peace of God, which is deeper than all knowledge, will keep your hearts and minds in Christ Jesus.",
                    ylt = "and the peace of God, that is surpassing all understanding, shall guard your hearts and your thoughts in Christ Jesus.",
                    dby = "and the peace of God, which surpasses every understanding, shall guard your hearts and your thoughts by Christ Jesus.",
                    dra = "And the peace of God, which surpasseth all understanding, keep your hearts and minds in Christ Jesus."
                ),
                v(
                    book = "Philippians", chapter = 4, verse = 8,
                    web = "Finally, brothers, whatever things are true, whatever things are honorable, whatever things are just, whatever things are pure, whatever things are lovely, whatever things are of good report: if there is any virtue and if there is any praise, think about these things.",
                    bsb = "Finally, brothers, whatever is true, whatever is honorable, whatever is right, whatever is pure, whatever is lovely, whatever is admirable—if anything is excellent or praiseworthy—think on these things.",
                    kjv = "Finally, brethren, whatsoever things are true, whatsoever things are honest, whatsoever things are just, whatsoever things are pure, whatsoever things are lovely, whatsoever things are of good report; if there be any virtue, and if there be any praise, think on these things.",
                    asv = "Finally, brethren, whatsoever things are true, whatsoever things are honorable, whatsoever things are just, whatsoever things are pure, whatsoever things are lovely, whatsoever things are of good report; if there be any virtue, and if there be any praise, think on these things.",
                    bbe = "For the rest, my brothers, whatever things are true, whatever things have honour, whatever things are upright, whatever things are holy, whatever things are beautiful, whatever things are of value, if there is any virtue and if there is any praise, give thought to these things.",
                    ylt = "As to the rest, brethren, as many things as are true, as many as are honourable, as many as are righteous, as many as are pure, as many as are lovely, as many as are of good report, if any worthiness, and if any praise, these things think upon;",
                    dby = "For the rest, brethren, whatsoever things are true, whatsoever things are noble, whatsoever things are just, whatsoever things are pure, whatsoever things are lovely, whatsoever things are of good report; if there be any virtue and if any praise, think on these things.",
                    dra = "For the rest, brethren, whatsoever things are true, whatsoever modest, whatsoever just, whatsoever holy, whatsoever lovely, whatsoever of good fame, if there be any virtue, if any praise of discipline, think on these things."
                ),
                v(
                    book = "Philippians", chapter = 4, verse = 13,
                    web = "I can do all things through Christ, who strengthens me.",
                    bsb = "I can do all things through Christ who gives me strength.",
                    kjv = "I can do all things through Christ which strengtheneth me.",
                    asv = "I can do all things in him that strengtheneth me.",
                    bbe = "I am able to do all things through him who gives me strength.",
                    ylt = "For all things I have strength, in Christ's strengthening me;",
                    dby = "I have strength for all things in him that gives me power.",
                    dra = "I can do all things in him who strengtheneth me."
                )
            )
        ),
        BibleChapter(
            book = "James",
            chapter = 1,
            summary = "Asking God for wisdom in faith and living as doers of the Word.",
            verses = listOf(
                v(
                    book = "James", chapter = 1, verse = 5,
                    web = "But if any of you lacks wisdom, let him ask of God, who gives to all liberally and without reproach, and it will be given to him.",
                    bsb = "Now if any of you lacks wisdom, he should ask God, who gives generously to all without finding fault, and it will be given to him.",
                    kjv = "If any of you lack wisdom, let him ask of God, that giveth to all men liberally, and upbraideth not; and it shall be given him.",
                    asv = "But if any of you lacketh wisdom, let him ask of God, who giveth to all liberally and upbraideth not; and it shall be given him.",
                    bbe = "But if any man among you is without wisdom, let him make his request to God, who gives freely to all without an unkind word, and it will be given to him.",
                    ylt = "and if any of you do lack wisdom, let him ask from God, who is giving to all liberally, and not reproaching, and it shall be given to him;",
                    dby = "But if any one of you lack wisdom, let him ask of God, who gives to all freely and reproaches not, and it shall be given to him:",
                    dra = "But if any of you want wisdom, let him ask of God, who giveth to all men abundantly, and upbraideth not; and it shall be given him."
                ),
                v(
                    book = "James", chapter = 1, verse = 17,
                    web = "Every good gift and every perfect gift is from above, coming down from the Father of lights, with whom can be no variation nor turning shadow.",
                    bsb = "Every good and perfect gift is from above, coming down from the Father of the heavenly lights, with whom there is no change or shifting shadow.",
                    kjv = "Every good gift and every perfect gift is from above, and cometh down from the Father of lights, with whom is no variableness, neither shadow of turning.",
                    asv = "Every good gift and every perfect gift is from above, coming down from the Father of lights, with whom can be no variation, neither shadow that is cast by turning.",
                    bbe = "Every good and true thing is given to us from heaven, coming from the Father of lights, with whom there is no change or any shade made by turning.",
                    ylt = "every good giving, and every perfect gift is from above, coming down from the Father of the lights, with whom is no variation, or shadow of turning;",
                    dby = "Every good gift and every perfect gift comes down from above, from the Father of lights, with whom is no variation nor shadow of turning.",
                    dra = "Every best gift, and every perfect gift, is from above, coming down from the Father of lights, with whom there is no change, nor shadow of alteration."
                ),
                v(
                    book = "James", chapter = 1, verse = 22,
                    web = "But be doers of the word, and not only hearers, deluding your own selves.",
                    bsb = "Be doers of the word, and not hearers only. Otherwise, you are deceiving yourselves.",
                    kjv = "But be ye doers of the word, and not hearers only, deceiving your own selves.",
                    asv = "But be ye doers of the word, and not hearers only, deluding your own selves.",
                    bbe = "But be doers of the word, and not only hearers of it, putting a false idea into your minds.",
                    ylt = "and become ye doers of the word, and not hearers only, deceiving yourselves,",
                    dby = "But be ye doers of the word and not hearers only, beguiling yourselves.",
                    dra = "But be ye doers of the word, and not hearers only, deceiving your own selves."
                )
            )
        ),
        BibleChapter(
            book = "Revelation",
            chapter = 21,
            summary = "A new heaven and a new earth where God dwells with His people and wipes away every tear.",
            verses = listOf(
                v(
                    book = "Revelation", chapter = 21, verse = 3,
                    web = "I heard a loud voice out of heaven saying, \"Behold, God's dwelling is with people, and he will dwell with them, and they will be his people, and God himself will be with them as their God.\"",
                    bsb = "And I heard a loud voice from the throne saying: \"Behold, the dwelling place of God is with man, and He will dwell with them. They will be His people, and God Himself will be with them as their God.\"",
                    kjv = "And I heard a great voice out of heaven saying, Behold, the tabernacle of God is with men, and he will dwell with them, and they shall be his people, and God himself shall be with them, and be their God.",
                    asv = "And I heard a great voice out of the throne saying, Behold, the tabernacle of God is with men, and he shall dwell with them, and they shall be his peoples, and God himself shall be with them, and be their God.",
                    bbe = "And a great voice came out of the high seat, saying, See, the tent of God is with men, and he will make his living-place with them, and they will be his people, and God himself will be with them, and be their God.",
                    ylt = "and I heard a great voice out of the heaven, saying, 'Lo, the tabernacle of God is with men, and He will tabernacle with them, and they shall be His peoples, and God Himself shall be with them -- their God,",
                    dby = "And I heard a loud voice out of the heaven, saying, Behold, the tabernacle of God is with men, and he shall tabernacle with them, and they shall be his people, and God himself shall be with them, their God.",
                    dra = "And I heard a great voice from the throne, saying: Behold the tabernacle of God with men, and he will dwell with them. And they shall be his people; and God himself with them shall be their God."
                ),
                v(
                    book = "Revelation", chapter = 21, verse = 4,
                    web = "He will wipe away every tear from their eyes. Death will be no more; neither will there be mourning, nor crying, nor pain any more. The first things have passed away.",
                    bsb = "\"He will wipe away every tear from their eyes, and there will be no more death or mourning or crying or pain, for the former things have passed away.\"",
                    kjv = "And God shall wipe away all tears from their eyes; and there shall be no more death, neither sorrow, nor crying, neither shall there be any more pain: for the former things are passed away.",
                    asv = "and he shall wipe away every tear from their eyes; and death shall be no more; neither shall there be mourning, nor crying, nor pain, any more: the first things are passed away.",
                    bbe = "And he will put an end to all their weeping; and there will be no more death, or sorrow, or crying, or pain; for the first things have come to an end.",
                    ylt = "and God shall wipe away every tear from their eyes, and the death shall not be any more, nor sorrow, nor crying, nor shall there be any more pain, because the first things did go away.'",
                    dby = "And he shall wipe away every tear from their eyes; and death shall not exist any more, nor grief, nor cry, nor distress shall exist any more, for the former things have passed away.",
                    dra = "And God shall wipe away all tears from their eyes: and death shall be no more, nor mourning, nor crying, nor sorrow shall be any more, for the former things are passed away."
                )
            )
        )
    )

    val books: List<BibleBookInfo> = BibleCanonMeta.all66Books.map { meta ->
        val bundled = chapters
            .filter { it.book.equals(meta.name, ignoreCase = true) }
            .map { it.chapter }
            .sorted()
        BibleBookInfo(
            number = meta.number,
            name = meta.name,
            testament = meta.testament,
            totalChapters = meta.totalChapters,
            bundledChapters = bundled,
            themeSummary = meta.themeSummary
        )
    }

    fun findBundledChapter(book: String, chapter: Int): BibleChapter? =
        chapters.firstOrNull { it.book.equals(book, ignoreCase = true) && it.chapter == chapter }

    fun getChapter(book: String, chapter: Int): BibleChapter =
        findBundledChapter(book, chapter)
            ?: chapters.first { it.book == "John" && it.chapter == 3 }

    fun searchVerses(query: String, translationCode: String): List<BibleVerseItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return chapters.flatMap { it.verses }.filter { verse ->
            verse.textFor(translationCode).lowercase().contains(q) ||
                verse.reference.lowercase().contains(q)
        }
    }

    fun verseOfTheDay(): BibleVerseItem {
        val allFeatured = listOf(
            getChapter("Philippians", 4).verses.first { it.verse == 7 },
            getChapter("Psalms", 23).verses.first { it.verse == 1 },
            getChapter("John", 3).verses.first { it.verse == 16 },
            getChapter("Isaiah", 40).verses.first { it.verse == 31 },
            getChapter("Proverbs", 3).verses.first { it.verse == 5 },
            getChapter("Romans", 8).verses.first { it.verse == 28 },
            getChapter("Matthew", 5).verses.first { it.verse == 14 }
        )
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return allFeatured[dayOfYear % allFeatured.size]
    }

    val readingPlans: List<ReadingPlan> = listOf(
        ReadingPlan(
            id = "peace_in_christ",
            title = "7 Days of Peace in Christ",
            subtitle = "Quiet anxiety through Scripture & prayer",
            category = "Devotional",
            days = listOf(
                ReadingPlanDay(1, "The Shepherd Who Leads", "Begin with stillness. God does not rush you; He leads beside quiet waters.", "Psalms", 23, 1),
                ReadingPlanDay(2, "Shelter in the Almighty", "Rest in the truth that God's faithfulness is a shield around your life.", "Psalms", 91, 1),
                ReadingPlanDay(3, "Trust Beyond Understanding", "Surrender the questions you cannot solve today to God's wisdom.", "Proverbs", 3, 5),
                ReadingPlanDay(4, "Strength Renewed", "Waiting on God is not passive—it is where weary hearts receive wings.", "Isaiah", 40, 31),
                ReadingPlanDay(5, "Peace That Surpasses", "Trade worry for prayerful thanksgiving and let Christ guard your mind.", "Philippians", 4, 7),
                ReadingPlanDay(6, "Untroubled Hearts", "Jesus offers a peace the world cannot manufacture or take away.", "John", 14, 27),
                ReadingPlanDay(7, "Inseparable Love", "Nothing in all creation can separate you from the love of God.", "Romans", 8, 39)
            )
        ),
        ReadingPlan(
            id = "sermon_and_light",
            title = "Walking in the Light",
            subtitle = "5-day Bible study on Gospel witness & love",
            category = "Bible Study",
            days = listOf(
                ReadingPlanDay(1, "The Word Became Flesh", "Contemplate Christ stepping into our darkness with grace and truth.", "John", 1, 14),
                ReadingPlanDay(2, "Salt & Light", "See how humble peacemaking illuminates your family and workplace.", "Matthew", 5, 14),
                ReadingPlanDay(3, "Seek First the Kingdom", "Realign daily priorities around God's Kingdom and righteousness.", "Matthew", 6, 33),
                ReadingPlanDay(4, "The Greatest Command", "Let patience and kindness shape every conversation in fellowship.", "1 Corinthians", 13, 4),
                ReadingPlanDay(5, "Doers of the Word", "Put Scripture into loving action this week.", "James", 1, 22)
            )
        ),
        ReadingPlan(
            id = "eternal_hope",
            title = "Anchored in Hope",
            subtitle = "4-day study from Creation to New Creation",
            category = "Theology",
            days = listOf(
                ReadingPlanDay(1, "In the Beginning", "Everything begins with God's speaking light into empty spaces.", "Genesis", 1, 3),
                ReadingPlanDay(2, "So Loved the World", "The heart of the Gospel: sacrificial love giving eternal life.", "John", 3, 16),
                ReadingPlanDay(3, "Working for Good", "God weaves even difficult seasons into redemptive purpose.", "Romans", 8, 28),
                ReadingPlanDay(4, "Every Tear Wiped Away", "Look forward to the day God dwells with His people forever.", "Revelation", 21, 4)
            )
        )
    )

    private fun v(
        book: String,
        chapter: Int,
        verse: Int,
        web: String,
        bsb: String,
        kjv: String,
        asv: String,
        bbe: String,
        ylt: String,
        dby: String,
        dra: String
    ): BibleVerseItem = BibleVerseItem(
        book = book,
        chapter = chapter,
        verse = verse,
        translations = mapOf(
            "WEB" to web,
            "BSB" to bsb,
            "KJV" to kjv,
            "ASV" to asv,
            "BBE" to bbe,
            "YLT" to ylt,
            "DBY" to dby,
            "DRA" to dra
        )
    )
}
