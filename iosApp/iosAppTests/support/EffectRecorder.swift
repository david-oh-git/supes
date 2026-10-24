import Combine

final class EffectRecorder<Effect> {

    private(set) var values: [Effect] = []

    private var cancellable: AnyCancellable?

    init(publisher: AnyPublisher<Effect, Never>) {
        cancellable = publisher.sink { [weak self] value in
            self?.values.append(value)
        }
    }
}
