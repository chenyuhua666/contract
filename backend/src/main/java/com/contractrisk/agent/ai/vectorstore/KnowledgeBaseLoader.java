package com.contractrisk.agent.ai.vectorstore;

import com.contractrisk.agent.ai.embedding.EmbeddingService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 法律知识库初始化：应用启动时将内置法律条文加载到向量库
 * 后续可扩展为从数据库 t_knowledge 表加载
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeBaseLoader {

    private final VectorStore vectorStore;
    private final EmbeddingService embeddingService;

    @PostConstruct
    public void load() {
        if (vectorStore.size() > 0) return;

        log.info("开始加载法律知识库...");
        List<KnowledgeEntry> entries = builtinEntries();

        for (int i = 0; i < entries.size(); i++) {
            KnowledgeEntry e = entries.get(i);
            float[] embedding = embeddingService.embed(e.content());
            vectorStore.add(new VectorDocument(
                    "kb-" + i, e.content(), e.source(), e.category(), embedding
            ));
        }
        log.info("法律知识库加载完成，共 {} 条", vectorStore.size());
    }

    /**
     * 内置法律条文种子数据
     */
    private List<KnowledgeEntry> builtinEntries() {
        return List.of(
            new KnowledgeEntry(
                "当事人可以约定一方违约时应当根据违约情况向对方支付一定数额的违约金，也可以约定因违约产生的损失赔偿额的计算方法。约定的违约金低于造成的损失的，人民法院或者仲裁机构可以根据当事人的请求予以增加；约定的违约金过分高于造成的损失的，人民法院或者仲裁机构可以根据当事人的请求予以适当减少。",
                "《民法典》第585条", "违约责任"
            ),
            new KnowledgeEntry(
                "当事人一方不履行合同义务或者履行合同义务不符合约定的，应当承担继续履行、采取补救措施或者赔偿损失等违约责任。",
                "《民法典》第577条", "违约责任"
            ),
            new KnowledgeEntry(
                "当事人可以约定因违约产生的损失赔偿额的计算方法。损失赔偿额应当相当于因违约所造成的损失，包括合同履行后可以获得的利益；但是，不得超过违约一方订立合同时预见到或者应当预见到的因违约可能造成的损失。",
                "《民法典》第584条", "违约责任"
            ),
            new KnowledgeEntry(
                "合同中的下列免责条款无效：（一）造成对方人身损害的；（二）因故意或者重大过失造成对方财产损失的。",
                "《民法典》第506条", "免责条款"
            ),
            new KnowledgeEntry(
                "当事人应当按照约定全面履行自己的义务。当事人应当遵循诚信原则，根据合同的性质、目的和交易习惯履行通知、协助、保密等义务。",
                "《民法典》第509条", "合同履行"
            ),
            new KnowledgeEntry(
                "保密协议中，保密义务的范围应当明确界定，包括保密信息的定义、保密期限、保密义务的例外情形。保密期限不明确的，视为永久保密。",
                "商业秘密保护实践指引", "保密条款"
            ),
            new KnowledgeEntry(
                "自动续约条款应当明确约定：续约通知期限（通常为合同到期前30-90日）、续约条件、续约后的合同条款是否变更。未约定通知期限的，任一方均可在合理期限内提出不续约。",
                "合同起草实践指引", "自动续约"
            ),
            new KnowledgeEntry(
                "因合同纠纷提起的诉讼，由被告住所地或者合同履行地人民法院管辖。合同的双方当事人可以在书面合同中协议选择被告住所地、合同履行地、合同签订地、原告住所地、标的物所在地等与争议有实际联系的地点的人民法院管辖。",
                "《民事诉讼法》第35条", "争议解决"
            ),
            new KnowledgeEntry(
                "仲裁协议应当具有以下内容：（一）请求仲裁的意思表示；（二）仲裁事项；（三）选定的仲裁委员会。仲裁协议对仲裁事项或者仲裁委员会没有约定或者约定不明确的，当事人可以补充协议；达不成补充协议的，仲裁协议无效。",
                "《仲裁法》第16条", "争议解决"
            ),
            new KnowledgeEntry(
                "付款条款应明确约定：付款金额、付款时间节点、付款方式、逾期付款的违约责任。付款时间约定不明确的，债权人可以随时要求履行，债务人也可以随时履行，但应当给对方必要的准备时间。",
                "《民法典》第511条及合同实践", "付款条款"
            ),
            new KnowledgeEntry(
                "合同权利义务应当对等，一方享有的权利应当与其承担的义务相匹配。显失公平的合同条款，当事人可以请求人民法院或者仲裁机构予以撤销。",
                "《民法典》第151条", "权利义务对等"
            ),
            new KnowledgeEntry(
                "责任限制条款应当明确约定责任上限的计算方式，不得以格式条款方式排除对方主要权利。提供格式条款一方不合理地免除或者减轻其责任、加重对方责任、限制对方主要权利的，该条款无效。",
                "《民法典》第497条", "责任限制"
            )
        );
    }

    private record KnowledgeEntry(String content, String source, String category) {}
}
