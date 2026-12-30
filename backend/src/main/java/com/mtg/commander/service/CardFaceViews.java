package com.mtg.commander.service;

import com.mtg.commander.dto.GameStateDto.CardFaceDto;
import com.mtg.commander.model.Card;

import java.util.List;

final class CardFaceViews {
    private CardFaceViews() {
    }

    /** Front and back of a double-faced card, in that order. */
    static List<CardFaceDto> of(Card card) {
        return List.of(view(card.face(true)), view(card.face(false)));
    }

    private static CardFaceDto view(Card.Face face) {
        return new CardFaceDto(face.name(), face.text(), face.manaCost(), face.typeLine(), face.power(),
                face.toughness(), CardArtPaths.safeFilename(face.imagePath()));
    }
}
