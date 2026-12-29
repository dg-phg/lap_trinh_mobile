package com.vocabgo.app.data.local.database

import com.vocabgo.app.data.local.entity.SavedSentence
import com.vocabgo.app.data.local.entity.Topic
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.translation.SentenceAnalysis
import com.vocabgo.app.translation.WordToken

/**
 * Dữ liệu mẫu tiếng Trung phổ thông (Mandarin) cho VocabGo.
 * Lưu ý: Cấp độ HSK 1-6 được phân loại dựa trên danh mục HSK phổ biến phục vụ minh họa học tập.
 */
object SampleData {

    val defaultTopics: List<Topic> = listOf(
        Topic(topicId = 1, topicName = "Chào hỏi", description = "Các câu chào hỏi, cảm ơn và giao tiếp cơ bản hằng ngày"),
        Topic(topicId = 2, topicName = "Gia đình", description = "Từ vựng về các thành viên và sinh hoạt trong gia đình"),
        Topic(topicId = 3, topicName = "Trường học", description = "Từ vựng về học tập, lớp học, thầy cô và môn học"),
        Topic(topicId = 4, topicName = "Công việc", description = "Từ vựng công sở, nghề nghiệp và kỹ năng làm việc"),
        Topic(topicId = 5, topicName = "Ăn uống", description = "Món ăn, đồ uống và giao tiếp khi đi nhà hàng"),
        Topic(topicId = 6, topicName = "Mua sắm", description = "Hỏi giá, thanh toán và mua sắm hằng ngày"),
        Topic(topicId = 7, topicName = "Du lịch", description = "Hỏi đường, đặt phòng và trải nghiệm du lịch"),
        Topic(topicId = 8, topicName = "Thời gian", description = "Ngày tháng, giờ giấc và kế hoạch"),
        Topic(topicId = 9, topicName = "Giao thông", description = "Phương tiện di chuyển và đi lại trong thành phố"),
        Topic(topicId = 10, topicName = "Bạn bè", description = "Kết bạn, sở thích và giao tiếp xã hội")
    )

    fun createSampleVocabularies(): List<Vocabulary> {
        val now = System.currentTimeMillis()
        var idx = 0L
        fun v(
            chinese: String,
            pinyin: String,
            meaning: String,
            wordType: String,
            exZh: String,
            exPinyin: String,
            exVi: String,
            hsk: Int,
            topicId: Long,
            fav: Boolean = false
        ): Vocabulary {
            idx++
            return Vocabulary(
                chineseWord = chinese,
                pinyin = pinyin,
                vietnameseMeaning = meaning,
                wordType = wordType,
                exampleChinese = exZh,
                examplePinyin = exPinyin,
                exampleVietnamese = exVi,
                hskLevel = hsk,
                topicId = topicId,
                isFavorite = fav,
                createdAt = now - (65 - idx) * 60_000L
            )
        }

        return listOf(
            // 1. Chào hỏi (topicId = 1)
            v("你好", "Nǐ hǎo", "Xin chào", "Thán từ / Cụm từ", "你好，很高兴认识你。", "Nǐ hǎo, hěn gāoxìng rènshi nǐ.", "Xin chào, rất vui được làm quen với bạn.", 1, 1, true),
            v("谢谢", "Xièxie", "Cảm ơn", "Động từ", "谢谢你的帮助。", "Xièxie nǐ de bāngzhù.", "Cảm ơn sự giúp đỡ của bạn.", 1, 1, true),
            v("对不起", "Duìbuqǐ", "Xin lỗi", "Động từ / Cụm từ", "对不起，我来晚了。", "Duìbuqǐ, wǒ lái wǎn le.", "Xin lỗi, tôi đến muộn rồi.", 1, 1),
            v("再见", "Zàijiàn", "Tạm biệt", "Động từ", "老师，再见！", "Lǎoshī, zàijiàn!", "Thưa thầy/cô, tạm biệt ạ!", 1, 1),
            v("欢迎", "Huānyíng", "Hoan nghênh, chào mừng", "Động từ", "欢迎你来越南旅游。", "Huānyíng nǐ lái Yuènán lǚyóu.", "Chào mừng bạn đến Việt Nam du lịch.", 2, 1),
            v("客气", "Kèqi", "Khách sáo, lịch sự", "Tính từ", "别客气，请坐。", "Bié kèqi, qǐng zuò.", "Đừng khách sáo, mời ngồi.", 3, 1),

            // 2. Gia đình (topicId = 2)
            v("家", "Jiā", "Nhà, gia đình", "Danh từ", "我家有四口人。", "Wǒ jiā yǒu sì kǒu rén.", "Gia đình tôi có bốn người.", 1, 2, true),
            v("爸爸", "Bàba", "Bố, cha", "Danh từ", "我爸爸是医生。", "Wǒ bàba shì yīshēng.", "Bố tôi là bác sĩ.", 1, 2),
            v("妈妈", "Māma", "Mẹ", "Danh từ", "妈妈做的菜很好吃。", "Māma zuò de cài hěn hǎochī.", "Món ăn mẹ nấu rất ngon.", 1, 2),
            v("哥哥", "Gēge", "Anh trai", "Danh từ", "我哥哥在北京工作。", "Wǒ gēge zài Běijīng gōngzuò.", "Anh trai tôi làm việc ở Bắc Kinh.", 2, 2),
            v("关心", "Guānxīn", "Quan tâm", "Động từ", "父母非常关心我的学习。", "Fùmǔ fēicháng guānxīn wǒ de xuéxí.", "Bố mẹ rất quan tâm đến việc học của tôi.", 3, 2),
            v("温馨", "Wēnxīn", "Ấm áp, đầm ấm", "Tính từ", "这是一个温馨的家庭。", "Zhè shì yīgè wēnxīn de jiātíng.", "Đây là một gia đình đầm ấm.", 5, 2),

            // 3. Trường học (topicId = 3)
            v("学习", "Xuéxí", "Học tập", "Động từ", "我每天学习中文。", "Wǒ měitiān xuéxí Zhōngwén.", "Tôi học tiếng Trung mỗi ngày.", 1, 3, true),
            v("学生", "Xuésheng", "Học sinh, sinh viên", "Danh từ", "我是大学二年级的学生。", "Wǒ shì dàxué èr niánjí de xuésheng.", "Tôi là sinh viên năm hai đại học.", 1, 3),
            v("老师", "Lǎoshī", "Giáo viên", "Danh từ", "王老师教我们汉语。", "Wáng lǎoshī jiāo wǒmen Hànyǔ.", "Thầy Vương dạy chúng tôi tiếng Hán.", 1, 3),
            v("学校", "Xuéxiào", "Trường học", "Danh từ", "我们的学校很大很漂亮。", "Wǒmen de xuéxiào hěn dà hěn piàoliang.", "Trường học của chúng tôi rất rộng và đẹp.", 1, 3),
            v("复习", "Fùxí", "Ôn tập", "Động từ", "晚上我要复习生词。", "Wǎnshang wǒ yào fùxí shēngcí.", "Buổi tối tôi cần ôn tập từ mới.", 3, 3),
            v("奖学金", "Jiǎngxuéjīn", "Học bổng", "Danh từ", "她今年获得了全额奖学金。", "Tā jīnnián huòdé le quán'é jiǎngxuéjīn.", "Năm nay cô ấy đã đạt được học bổng toàn phần.", 4, 3),

            // 4. Công việc (topicId = 4)
            v("工作", "Gōngzuò", "Công việc, làm việc", "Danh từ / Động từ", "我很喜欢现在的工作。", "Wǒ hěn xǐhuan xiànzài de gōngzuò.", "Tôi rất thích công việc hiện tại.", 1, 4),
            v("公司", "Gōngsī", "Công ty", "Danh từ", "这家公司在河内。", "Zhè jiā gōngsī zài Hénèi.", "Công ty này ở Hà Nội.", 2, 4),
            v("会议", "Huìyì", "Cuộc họp, hội nghị", "Danh từ", "下午两点有一个重要会议。", "Xiàwǔ liǎng diǎn yǒu yīgè zhòngyào huìyì.", "Hai giờ chiều có một cuộc họp quan trọng.", 3, 4),
            v("经验", "Jīngyàn", "Kinh nghiệm", "Danh từ", "他有很多软件开发经验。", "Tā yǒu hěn duō ruǎnjiàn kāifā jīngyàn.", "Anh ấy có rất nhiều kinh nghiệm phát triển phần mềm.", 4, 4),
            v("效率", "Xiàolǜ", "Hiệu suất, hiệu quả", "Danh từ", "合理安排时间能提高效率。", "Hélǐ ānpái shíjiān néng tígāo xiàolǜ.", "Sắp xếp thời gian hợp lý có thể nâng cao hiệu suất.", 5, 4),
            v("协作", "Xiézuò", "Hợp tác, phối hợp", "Động từ / Danh từ", "团队协作是项目成功的关键。", "Tuánduì xiézuò shì xiàngmù chénggōng de guānjiàn.", "Phối hợp nhóm là chìa khóa thành công của dự án.", 6, 4),

            // 5. Ăn uống (topicId = 5)
            v("米饭", "Mǐfàn", "Cơm", "Danh từ", "中午我想吃米饭和青菜。", "Zhōngwǔ wǒ xiǎng chī mǐfàn hé qīngcài.", "Buổi trưa tôi muốn ăn cơm và rau xanh.", 1, 5),
            v("喝茶", "Hē chá", "Uống trà", "Cụm động từ", "爷爷每天早上都喝茶。", "Yéye měitiān zǎoshang dōu hē chá.", "Ông nội mỗi sáng đều uống trà.", 1, 5),
            v("好吃", "Hǎochī", "Ngon (đồ ăn)", "Tính từ", "越南河粉非常好吃。", "Yuènán héfěn fēicháng hǎochī.", "Phở Việt Nam vô cùng ngon.", 2, 5, true),
            v("菜单", "Càidān", "Thực đơn", "Danh từ", "服务员，请给我看一下菜单。", "Fúwùyuán, qǐng gěi wǒ kàn yīxià càidān.", "Phục vụ ơi, cho tôi xem thực đơn một chút.", 3, 5),
            v("营养", "Yíngyǎng", "Dinh dưỡng", "Danh từ", "早餐要吃得有营养。", "Zǎocān yào chī de yǒu yíngyǎng.", "Bữa sáng cần ăn cho đủ dinh dưỡng.", 5, 5),
            v("烹饪", "Pēngrèn", "Nấu nướng, ẩm thực", "Động từ / Danh từ", "她对中国传统烹饪很感兴趣。", "Tā duì Zhōngguó chuántǒng pēngrèn hěn gǎn xìngqù.", "Cô ấy rất hứng thú với ẩm thực truyền thống Trung Quốc.", 6, 5),

            // 6. Mua sắm (topicId = 6)
            v("多少钱", "Duōshao qián", "Bao nhiêu tiền", "Cụm nghi vấn", "请问这个苹果多少钱？", "Qǐngwèn zhège píngguǒ duōshao qián?", "Xin hỏi quả táo này bao nhiêu tiền?", 1, 6),
            v("衣服", "Yīfu", "Quần áo", "Danh từ", "这件衣服的颜色很好看。", "Zhè jiàn yīfu de yánsè hěn hǎokàn.", "Màu sắc của chiếc áo này rất đẹp.", 1, 6),
            v("便宜", "Piányi", "Rẻ", "Tính từ", "这家超市的东西很便宜。", "Zhè jiā chāoshì de dōngxi hěn piányi.", "Đồ ở siêu thị này rất rẻ.", 2, 6),
            v("打折", "Dǎzhé", "Giảm giá", "Động từ", "周末商场全部商品打折。", "Zhōumò shāngchǎng quánbù shāngpǐn dǎzhé.", "Cuối tuần trung tâm thương mại giảm giá toàn bộ sản phẩm.", 4, 6),
            v("质量", "Zhìliàng", "Chất lượng", "Danh từ", "这双鞋的质量非常好。", "Zhè shuāng xié de zhìliàng fēicháng hǎo.", "Chất lượng của đôi giày này cực kỳ tốt.", 4, 6),
            v("性价比", "Xìngjiàbǐ", "Tỷ lệ giá trị trên giá thành", "Danh từ", "这款手机的性价比很高。", "Zhè kuǎn shǒujī de xìngjiàbǐ hěn gāo.", "Chiếc điện thoại này có hiệu năng trên giá thành rất cao.", 6, 6),

            // 7. Du lịch (topicId = 7)
            v("旅游", "Lǚyóu", "Du lịch", "Động từ", "暑假我打算去上海旅游。", "Shǔjià wǒ dǎsuàn qù Shànghǎi lǚyóu.", "Kỳ nghỉ hè tôi dự định đi Thượng Hải du lịch.", 2, 7),
            v("酒店", "Jiǔdiàn", "Khách sạn", "Danh từ", "我们已经预订好了酒店。", "Wǒmen yǐjīng yùdìng hǎo le jiǔdiàn.", "Chúng tôi đã đặt xong khách sạn rồi.", 3, 7),
            v("护照", "Hùzhào", "Hộ chiếu", "Danh từ", "出国前别忘了带护照。", "Chūguó qián bié wàng le dài hùzhào.", "Trước khi ra nước ngoài đừng quên mang hộ chiếu.", 3, 7),
            v("风景", "Fēngjǐng", "Phong cảnh", "Danh từ", "下龙湾的风景美极了。", "Xiàlóngwān de fēngjǐng měi jí le.", "Phong cảnh Vịnh Hạ Long đẹp tuyệt vời.", 4, 7),
            v("纪念品", "Jìniànpǐn", "Đồ lưu niệm", "Danh từ", "我给朋友买了一些纪念品。", "Wǒ gěi péngyou mǎi le yīxiē jìniànpǐn.", "Tôi đã mua một ít đồ lưu niệm cho bạn bè.", 5, 7),
            v("名胜古迹", "Míngshèng gǔjì", "Danh lam thắng cảnh, di tích cổ", "Thành ngữ / Danh từ", "北京有许多著名的名胜古迹。", "Běijīng yǒu xǔduō zhùmíng de míngshèng gǔjì.", "Bắc Kinh có rất nhiều danh lam thắng cảnh nổi tiếng.", 6, 7),

            // 8. Thời gian (topicId = 8)
            v("今天", "Jīntiān", "Hôm nay", "Danh từ", "今天天气非常晴朗。", "Jīntiān tiānqì fēicháng qínglǎng.", "Thời tiết hôm nay vô cùng quang đãng.", 1, 8),
            v("明天", "Míngtiān", "Ngày mai", "Danh từ", "明天上午我有汉语课。", "Míngtiān shàngwǔ wǒ yǒu Hànyǔ kè.", "Sáng mai tôi có tiết tiếng Hán.", 1, 8),
            v("现在", "Xiànzài", "Bây giờ", "Danh từ", "现在是早上八点半。", "Xiànzài shì zǎoshang bā diǎn bàn.", "Bây giờ là tám giờ rưỡi sáng.", 1, 8),
            v("时间", "Shíjiān", "Thời gian", "Danh từ", "请珍惜每一分钟的时间。", "Qǐng zhēnxī měi yī fēnzhōng de shíjiān.", "Hãy trân trọng từng phút thời gian.", 2, 8),
            v("按时", "Ànshí", "Đúng giờ", "Phó từ", "我们必须按时完成作业。", "Wǒmen bìxū ànshí wánchéng zuòyè.", "Chúng ta bắt buộc phải hoàn thành bài tập đúng giờ.", 4, 8),
            v("瞬间", "Shùnjiān", "Khoảnh khắc, chớp mắt", "Danh từ", "美好的瞬间值得永远记住。", "Měihǎo de shùnjiān zhídé yǒngyuǎn jìzhù.", "Khoảnh khắc tươi đẹp đáng để ghi nhớ mãi mãi.", 5, 8),

            // 9. Giao thông (topicId = 9)
            v("飞机", "Fēijī", "Máy bay", "Danh từ", "我坐飞机去胡志明市。", "Wǒ zuò fēijī qù Húzhìmíngshì.", "Tôi đi máy bay đến Thành phố Hồ Chí Minh.", 1, 9),
            v("出租车", "Chūzūchē", "Xe taxi", "Danh từ", "下雨了，我们打出租车吧。", "Xiàyǔ le, wǒmen dǎ chūzūchē ba.", "Trời mưa rồi, chúng ta bắt taxi đi.", 1, 9),
            v("地铁", "Dìtiě", "Tàu điện ngầm", "Danh từ", "坐地铁上班又快又方便。", "Zuò dìtiě shàngbān yòu kuài yòu fāngbiàn.", "Đi tàu điện ngầm đi làm vừa nhanh vừa tiện.", 3, 9),
            v("交通", "Jiāotōng", "Giao thông", "Danh từ", "早高峰的时候交通很拥堵。", "Zǎo gāofēng de shíhou jiāotōng hěn yōngdǔ.", "Vào giờ cao điểm sáng giao thông rất ùn tắc.", 4, 9),
            v("遵守", "Zūnshǒu", "Tuân thủ", "Động từ", "每个人都应该遵守交通规则。", "Měi gè rén dōu yīnggāi zūnshǒu jiāotōng guīzé.", "Mỗi người đều nên tuân thủ luật giao thông.", 5, 9),
            v("枢纽", "Shūniǔ", "Đầu mối (giao thông), trung tâm", "Danh từ", "这座城市是重要的交通枢纽。", "Zhè zuò chéngshì shì zhòngyào de jiāotōng shūniǔ.", "Thành phố này là một đầu mối giao thông quan trọng.", 6, 9),

            // 10. Bạn bè (topicId = 10)
            v("朋友", "Péngyou", "Bạn bè", "Danh từ", "他是我最好的朋友。", "Tā shì wǒ zuì hǎo de péngyou.", "Cậu ấy là người bạn tốt nhất của tôi.", 1, 10, true),
            v("喜欢", "Xǐhuan", "Thích", "Động từ", "我喜欢学习中文。", "Wǒ xǐhuan xuéxí Zhōngwén.", "Tôi thích học tiếng Trung.", 1, 10),
            v("帮助", "Bāngzhù", "Giúp đỡ", "Động từ / Danh từ", "朋友之间应该互相帮助。", "Péngyou zhījiān yīnggāi hùxiāng bāngzhù.", "Giữa bạn bè nên giúp đỡ lẫn nhau.", 2, 10),
            v("聊天", "Liáotiān", "Trò chuyện, tán gẫu", "Động từ", "周末我常和朋友喝咖啡聊天。", "Zhōumò wǒ cháng hé péngyou hē kāfēi liáotiān.", "Cuối tuần tôi thường uống cà phê trò chuyện với bạn bè.", 3, 10),
            v("信任", "Xìnrèn", "Tin tưởng, tín nhiệm", "Động từ / Danh từ", "真正的友谊建立在信任之上。", "Zhēnzhèng de yǒuyì jiànlì zài xìnrèn zhī shàng.", "Tình bạn đích thực được xây dựng trên sự tin tưởng.", 5, 10),
            v("默契", "Mòqì", "Ăn ý, tâm đầu ý hợp", "Danh từ / Tính từ", "我们合作多年，非常有默契。", "Wǒmen hézuò duōnián, fēicháng yǒu mòqì.", "Chúng tôi hợp tác nhiều năm, vô cùng ăn ý.", 6, 10)
        )
    }

    /**
     * 12 câu tiếng Trung mẫu kèm Pinyin, nghĩa tiếng Việt, phân tích từng từ và cấu trúc ngữ pháp.
     * Dùng cho chế độ Demo Offline minh bạch và khởi tạo câu mẫu đã lưu.
     */
    val sampleSentences: List<SentenceAnalysis> = listOf(
        SentenceAnalysis(
            chineseSentence = "我每天都学习中文。",
            pinyin = "Wǒ měitiān dōu xuéxí Zhōngwén.",
            vietnameseTranslation = "Tôi học tiếng Trung mỗi ngày.",
            words = listOf(
                WordToken("我", "Wǒ", "Tôi", "Đại từ"),
                WordToken("每天", "měitiān", "Mỗi ngày", "Danh từ thời gian"),
                WordToken("都", "dōu", "Đều", "Phó từ"),
                WordToken("学习", "xuéxí", "Học tập", "Động từ"),
                WordToken("中文", "Zhōngwén", "Tiếng Trung", "Danh từ")
            ),
            grammarExplanation = "Cấu trúc: Chủ ngữ + 每天 + 都 + Động từ + Tân ngữ. Phó từ 都 (đều) đi sau 每天 để nhấn mạnh tính lặp lại đều đặn hằng ngày.",
            similarExample = "他每天都去图书馆看书。(Tā měitiān dōu qù túshūguǎn kànshū. – Anh ấy mỗi ngày đều đến thư viện đọc sách.)"
        ),
        SentenceAnalysis(
            chineseSentence = "我喜欢学习中文。",
            pinyin = "Wǒ xǐhuan xuéxí Zhōngwén.",
            vietnameseTranslation = "Tôi thích học tiếng Trung.",
            words = listOf(
                WordToken("我", "Wǒ", "Tôi", "Đại từ"),
                WordToken("喜欢", "xǐhuan", "Thích", "Động từ"),
                WordToken("学习", "xuéxí", "Học tập", "Động từ"),
                WordToken("中文", "Zhōngwén", "Tiếng Trung", "Danh từ")
            ),
            grammarExplanation = "Cấu trúc: Chủ ngữ + 喜欢 + Động từ / Cụm động từ. Dùng để diễn đạt sở thích làm một việc gì đó.",
            similarExample = "她喜欢听音乐。(Tā xǐhuan tīng yīnyuè. – Cô ấy thích nghe nhạc.)"
        ),
        SentenceAnalysis(
            chineseSentence = "你好，很高兴认识你。",
            pinyin = "Nǐ hǎo, hěn gāoxìng rènshi nǐ.",
            vietnameseTranslation = "Xin chào, rất vui được làm quen với bạn.",
            words = listOf(
                WordToken("你好", "Nǐ hǎo", "Xin chào", "Cụm chào hỏi"),
                WordToken("很", "hěn", "Rất", "Phó từ mức độ"),
                WordToken("高兴", "gāoxìng", "Vui mừng", "Tính từ"),
                WordToken("认识", "rènshi", "Quen biết, làm quen", "Động từ"),
                WordToken("你", "nǐ", "Bạn", "Đại từ")
            ),
            grammarExplanation = "Cấu trúc: 很 + Tính từ cảm xúc (高兴) + Động từ (认识) + Tân ngữ. Đây là mẫu câu chào hỏi lịch sự chuẩn khi gặp lần đầu.",
            similarExample = "很高兴今天见到大家。(Hěn gāoxìng jīntiān jiàndào dàjiā. – Rất vui được gặp mọi người hôm nay.)"
        ),
        SentenceAnalysis(
            chineseSentence = "请问这个苹果多少钱？",
            pinyin = "Qǐngwèn zhège píngguǒ duōshao qián?",
            vietnameseTranslation = "Xin hỏi quả táo này bao nhiêu tiền?",
            words = listOf(
                WordToken("请问", "Qǐngwèn", "Xin hỏi", "Động từ lịch sự"),
                WordToken("这个", "zhège", "Cái này, quả này", "Đại từ chỉ thị"),
                WordToken("苹果", "píngguǒ", "Quả táo", "Danh từ"),
                WordToken("多少", "duōshao", "Bao nhiêu", "Đại từ nghi vấn"),
                WordToken("钱", "qián", "Tiền", "Danh từ")
            ),
            grammarExplanation = "Cấu trúc hỏi giá: 请问 + Danh từ + 多少钱？ Dùng 请问 ở đầu câu để tăng sự lịch sự khi mua sắm.",
            similarExample = "请问这杯咖啡多少钱？(Qǐngwèn zhè bēi kāfēi duōshao qián? – Xin hỏi ly cà phê này bao nhiêu tiền?)"
        ),
        SentenceAnalysis(
            chineseSentence = "今天天气非常晴朗。",
            pinyin = "Jīntiān tiānqì fēicháng qínglǎng.",
            vietnameseTranslation = "Thời tiết hôm nay vô cùng quang đãng.",
            words = listOf(
                WordToken("今天", "Jīntiān", "Hôm nay", "Danh từ thời gian"),
                WordToken("天气", "tiānqì", "Thời tiết", "Danh từ"),
                WordToken("非常", "fēicháng", "Vô cùng, rất", "Phó từ mức độ"),
                WordToken("晴朗", "qínglǎng", "Quang đãng, trong xanh", "Tính từ")
            ),
            grammarExplanation = "Cấu trúc câu vị ngữ tính từ: Chủ ngữ + Phó từ mức độ (非常) + Tính từ (晴朗), không cần dùng động từ 是.",
            similarExample = "这里冬天非常冷。(Zhèlǐ dōngtiān fēicháng lěng. – Mùa đông ở đây vô cùng lạnh.)"
        ),
        SentenceAnalysis(
            chineseSentence = "明天上午我有汉语课。",
            pinyin = "Míngtiān shàngwǔ wǒ yǒu Hànyǔ kè.",
            vietnameseTranslation = "Sáng mai tôi có tiết tiếng Hán.",
            words = listOf(
                WordToken("明天", "Míngtiān", "Ngày mai", "Danh từ thời gian"),
                WordToken("上午", "shàngwǔ", "Buổi sáng", "Danh từ thời gian"),
                WordToken("我", "wǒ", "Tôi", "Đại từ"),
                WordToken("有", "yǒu", "Có", "Động từ"),
                WordToken("汉语", "Hànyǔ", "Tiếng Hán", "Danh từ"),
                WordToken("课", "kè", "Tiết học, môn học", "Danh từ")
            ),
            grammarExplanation = "Trạng ngữ thời gian sắp xếp từ lớn đến nhỏ: 明天 (ngày mai) → 上午 (buổi sáng), đứng trước hoặc sau chủ ngữ.",
            similarExample = "今天下午我有一节英语课。(Jīntiān xiàwǔ wǒ yǒu yī jié Yīngyǔ kè. – Chiều nay tôi có một tiết tiếng Anh.)"
        ),
        SentenceAnalysis(
            chineseSentence = "谢谢你的帮助。",
            pinyin = "Xièxie nǐ de bāngzhù.",
            vietnameseTranslation = "Cảm ơn sự giúp đỡ của bạn.",
            words = listOf(
                WordToken("谢谢", "Xièxie", "Cảm ơn", "Động từ"),
                WordToken("你", "nǐ", "Bạn", "Đại từ"),
                WordToken("的", "de", "Của", "Trợ từ kết cấu"),
                WordToken("帮助", "bāngzhù", "Sự giúp đỡ", "Danh từ")
            ),
            grammarExplanation = "Cấu trúc sở hữu: Đại từ + 的 + Danh từ (你的帮助 = sự giúp đỡ của bạn).",
            similarExample = "谢谢大家的关心。(Xièxie dàjiā de guānxīn. – Cảm ơn sự quan tâm của mọi người.)"
        ),
        SentenceAnalysis(
            chineseSentence = "我家有四口人。",
            pinyin = "Wǒ jiā yǒu sì kǒu rén.",
            vietnameseTranslation = "Gia đình tôi có bốn người.",
            words = listOf(
                WordToken("我", "Wǒ", "Tôi", "Đại từ"),
                WordToken("家", "jiā", "Nhà, gia đình", "Danh từ"),
                WordToken("有", "yǒu", "Có", "Động từ"),
                WordToken("四", "sì", "Bốn", "Số từ"),
                WordToken("口", "kǒu", "Khẩu (lượng từ cho người trong nhà)", "Lượng từ"),
                WordToken("人", "rén", "Người", "Danh từ")
            ),
            grammarExplanation = "Lượng từ 口 (kǒu) được dùng chuyên biệt để đếm số thành viên trong gia đình: Số từ + 口 + 人.",
            similarExample = "你家有几口人？(Nǐ jiā yǒu jǐ kǒu rén? – Gia đình bạn có mấy người?)"
        ),
        SentenceAnalysis(
            chineseSentence = "坐地铁上班又快又方便。",
            pinyin = "Zuò dìtiě shàngbān yòu kuài yòu fāngbiàn.",
            vietnameseTranslation = "Đi tàu điện ngầm đi làm vừa nhanh vừa tiện.",
            words = listOf(
                WordToken("坐", "Zuò", "Ngồi, đi (phương tiện)", "Động từ"),
                WordToken("地铁", "dìtiě", "Tàu điện ngầm", "Danh từ"),
                WordToken("上班", "shàngbān", "Đi làm", "Động từ"),
                WordToken("又", "yòu", "Vừa", "Phó từ"),
                WordToken("快", "kuài", "Nhanh", "Tính từ"),
                WordToken("方便", "fāngbiàn", "Thuận tiện", "Tính từ")
            ),
            grammarExplanation = "Cấu trúc song song: 又 + Tính từ 1 + 又 + Tính từ 2 (vừa... vừa...), diễn tả hai đặc điểm cùng tồn tại.",
            similarExample = "这家店的菜又便宜又好吃。(Zhè jiā diàn de cài yòu piányi yòu hǎochī. – Đồ ăn quán này vừa rẻ vừa ngon.)"
        ),
        SentenceAnalysis(
            chineseSentence = "越南河粉非常好吃。",
            pinyin = "Yuènán héfěn fēicháng hǎochī.",
            vietnameseTranslation = "Phở Việt Nam vô cùng ngon.",
            words = listOf(
                WordToken("越南", "Yuènán", "Việt Nam", "Danh từ riêng"),
                WordToken("河粉", "héfěn", "Phở", "Danh từ"),
                WordToken("非常", "fēicháng", "Vô cùng", "Phó từ"),
                WordToken("好吃", "hǎochī", "Ngon", "Tính từ")
            ),
            grammarExplanation = "Danh từ riêng 越南 làm định ngữ trực tiếp bổ nghĩa cho danh từ 河粉, kết hợp vị ngữ tính từ 非常好吃.",
            similarExample = "中国饺子也很好吃。(Zhōngguó jiǎozi yě hěn hǎochī. – Sủi cảo Trung Quốc cũng rất ngon.)"
        ),
        SentenceAnalysis(
            chineseSentence = "我们必须按时完成作业。",
            pinyin = "Wǒmen bìxū ànshí wánchéng zuòyè.",
            vietnameseTranslation = "Chúng ta bắt buộc phải hoàn thành bài tập đúng giờ.",
            words = listOf(
                WordToken("我们", "Wǒmen", "Chúng ta", "Đại từ"),
                WordToken("必须", "bìxū", "Bắt buộc phải", "Phó từ"),
                WordToken("按时", "ànshí", "Đúng giờ", "Phó từ"),
                WordToken("完成", "wánchéng", "Hoàn thành", "Động từ"),
                WordToken("作业", "zuòyè", "Bài tập", "Danh từ")
            ),
            grammarExplanation = "Cấu trúc: Chủ ngữ + 必须 + Trạng ngữ (按时) + Động từ (完成) + Tân ngữ. 必须 nhấn mạnh yêu cầu bắt buộc.",
            similarExample = "大家必须遵守交通规则。(Dàjiā bìxū zūnshǒu jiāotōng guīzé. – Mọi người phải tuân thủ luật giao thông.)"
        ),
        SentenceAnalysis(
            chineseSentence = "朋友之间应该互相帮助。",
            pinyin = "Péngyou zhījiān yīnggāi hùxiāng bāngzhù.",
            vietnameseTranslation = "Giữa bạn bè nên giúp đỡ lẫn nhau.",
            words = listOf(
                WordToken("朋友", "Péngyou", "Bạn bè", "Danh từ"),
                WordToken("之间", "zhījiān", "Giữa", "Phương vị từ"),
                WordToken("应该", "yīnggāi", "Nên", "Động từ năng nguyện"),
                WordToken("互相", "hùxiāng", "Lẫn nhau", "Phó từ"),
                WordToken("帮助", "bāngzhù", "Giúp đỡ", "Động từ")
            ),
            grammarExplanation = "Cấu trúc: Danh từ + 之间 + 应该 + 互相 + Động từ. Dùng để nêu lời khuyên về mối quan hệ hai chiều.",
            similarExample = "同学之间应该互相学习。(Tóngxué zhījiān yīnggāi hùxiāng xuéxí. – Giữa bạn cùng lớp nên học hỏi lẫn nhau.)"
        )
    )

    fun createInitialSavedSentences(): List<SavedSentence> {
        val now = System.currentTimeMillis()
        return sampleSentences.take(3).mapIndexed { index, item ->
            SavedSentence(
                sourceText = item.chineseSentence,
                sourceLanguage = "ZH",
                targetLanguage = "VI",
                chineseSentence = item.chineseSentence,
                pinyin = item.pinyin,
                vietnameseTranslation = item.vietnameseTranslation,
                grammarNote = buildString {
                    append(item.grammarExplanation)
                    if (item.similarExample.isNotBlank()) {
                        append("\nVí dụ tương tự: ")
                        append(item.similarExample)
                    }
                },
                createdAt = now - (3 - index) * 3_600_000L,
                isFavorite = true
            )
        }
    }
}
