//package org.Agregador.helpers.IgualdadDeHechos.DEPRECATED;
//import ai.djl.Application;
//import ai.djl.ModelException;
//import ai.djl.inference.Predictor;
//import ai.djl.repository.zoo.Criteria;
//import ai.djl.repository.zoo.ModelZoo;
//import ai.djl.translate.TranslateException;
//import jakarta.annotation.PostConstruct;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//
//@Component
//public class BertEmbedder {
//
//    private Predictor<String, float[]> predictor;
//
//    @PostConstruct
//    public void init() throws IOException, ModelException {
//        Criteria<String, float[]> criteria = Criteria.builder()
//                .optApplication(Application.NLP.TEXT_EMBEDDING)
//                .setTypes(String.class, float[].class)
//                .optModelUrls("djl://ai.djl.huggingface/sentence-transformers/all-MiniLM-L6-v2")
//                .optEngine("PyTorch")
//                .build();
//
//        var model = ModelZoo.loadModel(criteria);
//        predictor = model.newPredictor();
//    }
//
//    public float[] embed(String texto) throws TranslateException {
//        return predictor.predict(texto);
//    }
//
//    public double cosineSimilarity(float[] v1, float[] v2) {
//        double dot = 0.0, norm1 = 0.0, norm2 = 0.0;
//        for (int i = 0; i < v1.length; i++) {
//            dot += v1[i] * v2[i];
//            norm1 += v1[i] * v1[i];
//            norm2 += v2[i] * v2[i];
//        }
//        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
//    }
//}