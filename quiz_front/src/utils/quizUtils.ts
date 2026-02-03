import { CategoryType, QuizStatus, QuestionType } from '@/types/quiz';

// Labels de traduction pour les catégories
export const categoryLabels: Record<CategoryType, string> = {
    [CategoryType.GENERAL_KNOWLEDGE]: 'Culture générale',
    [CategoryType.SCIENCE]: 'Science',
    [CategoryType.HISTORY]: 'Histoire',
    [CategoryType.SPORTS]: 'Sports',
    [CategoryType.ENTERTAINMENT]: 'Divertissement',
    [CategoryType.TECHNOLOGY]: 'Technologie',
    [CategoryType.ART]: 'Art',
    [CategoryType.LITERATURE]: 'Littérature',
    [CategoryType.GEOGRAPHY]: 'Géographie',
    [CategoryType.MATHEMATICS]: 'Mathématiques',
    [CategoryType.POP_CULTURE]: 'Culture populaire',
    [CategoryType.MUSIC]: 'Musique',
    [CategoryType.MOVIES]: 'Cinéma',
    [CategoryType.COMPUTER_SCIENCE]: 'Informatique',
    [CategoryType.BUSINESS]: 'Business',
    [CategoryType.HEALTH]: 'Santé',
    [CategoryType.EDUCATION]: 'Éducation',
    [CategoryType.GAMING]: 'Jeux vidéo',
};

// Liste des catégories pour les formulaires
export const categories = [
    { value: CategoryType.GENERAL_KNOWLEDGE, label: 'Culture générale' },
    { value: CategoryType.SCIENCE, label: 'Science' },
    { value: CategoryType.HISTORY, label: 'Histoire' },
    { value: CategoryType.SPORTS, label: 'Sports' },
    { value: CategoryType.ENTERTAINMENT, label: 'Divertissement' },
    { value: CategoryType.TECHNOLOGY, label: 'Technologie' },
    { value: CategoryType.ART, label: 'Art' },
    { value: CategoryType.LITERATURE, label: 'Littérature' },
    { value: CategoryType.GEOGRAPHY, label: 'Géographie' },
    { value: CategoryType.MATHEMATICS, label: 'Mathématiques' },
    { value: CategoryType.POP_CULTURE, label: 'Culture populaire' },
    { value: CategoryType.MUSIC, label: 'Musique' },
    { value: CategoryType.MOVIES, label: 'Cinéma' },
    { value: CategoryType.COMPUTER_SCIENCE, label: 'Informatique' },
    { value: CategoryType.BUSINESS, label: 'Business' },
    { value: CategoryType.HEALTH, label: 'Santé' },
    { value: CategoryType.EDUCATION, label: 'Éducation' },
    { value: CategoryType.GAMING, label: 'Jeux vidéo' },
];

// Labels de traduction pour les statuts
export const statusLabels: Record<QuizStatus, string> = {
    [QuizStatus.DRAFT]: 'Brouillon',
    [QuizStatus.PUBLISHED]: 'Publié',
    [QuizStatus.ARCHIVED]: 'Archivé',
};

// Labels de traduction pour les types de questions
export const questionTypeLabels: Record<QuestionType, string> = {
    [QuestionType.TRUE_FALSE]: 'Vrai / Faux',
    [QuestionType.MULTIPLE_CHOICE]: 'Choix multiples',
};

// Fonctions utilitaires
export const getCategoryLabel = (category: CategoryType): string => {
    return categoryLabels[category] || category;
};

export const getStatusLabel = (status: QuizStatus): string => {
    return statusLabels[status] || status;
};

export const getQuestionTypeLabel = (type: QuestionType): string => {
    return questionTypeLabels[type] || type;
};

export const formatTime = (seconds: number): string => {
    const minutes = Math.floor(seconds / 60);
    return `${minutes} min`;
};
