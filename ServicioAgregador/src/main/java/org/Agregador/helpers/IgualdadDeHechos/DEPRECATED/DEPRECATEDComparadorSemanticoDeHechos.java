package org.Agregador.helpers.IgualdadDeHechos.DEPRECATED;


//import ai.djl.translate.TranslateException;
//import org.Agregador.models.entities.Coleccion.Hecho;
//
//import org.springframework.stereotype.Component;
//
//@Component
//public class DEPRECATEDComparadorSemanticoDeHechos {
//
//    private final BertEmbedder embedder;
//    private final double umbral = 0.85; //SUJETO A MODIFICACION EL UMBRAL
//
//    public DEPRECATEDComparadorSemanticoDeHechos(BertEmbedder embedder) {
//        this.embedder = embedder;
//    }
//
//    public  Boolean sonEquivalentes(Hecho h1, Hecho h2) throws TranslateException {
//        String texto1 = h1.getTitulo();
//        String texto2 = h2.getTitulo();
//
//        float[] emb1 = embedder.embed(texto1);
//        float[] emb2 = embedder.embed(texto2);
//
//        double similitud = embedder.cosineSimilarity(emb1, emb2);
//        return similitud >= umbral;
//    }
//}
//

